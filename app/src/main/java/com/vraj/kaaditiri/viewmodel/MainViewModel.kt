package com.vraj.kaaditiri.viewmodel

import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.DeckGenerator
import com.vraj.kaaditiri.data.DeckGenerator.TOTAL_CARDS_IN_ONE_DECK
import com.vraj.kaaditiri.data.DeckGenerator.TOTAL_POINTS_IN_ONE_DECK
import com.vraj.kaaditiri.data.models.PlayedCardDto
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.domain.model.Card
import com.vraj.kaaditiri.domain.model.Suit
import com.vraj.kaaditiri.domain.repository.GameRepository
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.ui.model.PlayerDetails
import com.vraj.kaaditiri.ui.model.TeamDetails
import com.vraj.kaaditiri.util.AppToast
import com.vraj.kaaditiri.util.AuthScreenRoute
import com.vraj.kaaditiri.util.CardSerializer
import com.vraj.kaaditiri.util.HomeScreenRoute
import com.vraj.kaaditiri.util.SplashScreenRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.reflect.KClass

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: GameRepository,
    private val firebaseAuth: FirebaseAuth
) : BaseViewModel() {

    private val _startDestination = MutableStateFlow<KClass<*>>(SplashScreenRoute::class)
    val startDestination = _startDestination.asStateFlow()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _username = MutableStateFlow("")
    val username = _username.asStateFlow()

    private val _roomCode = MutableStateFlow("")
    val roomCode = _roomCode.asStateFlow()

    private val _selectedCard = MutableStateFlow<Card?>(null)
    var selectedCard = _selectedCard.asStateFlow()

    var isPlayingCard = false

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        viewModelScope.launch {
            val user = firebaseAuth.currentUser
            _startDestination.value = user?.let {
                HomeScreenRoute::class
            } ?: AuthScreenRoute::class
        }
    }

    init {
        firebaseAuth.addAuthStateListener(authStateListener)
    }

    override fun onCleared() {
        super.onCleared()
        firebaseAuth.removeAuthStateListener(authStateListener)
    }

    fun onUsernameChange(newName: String) {
        if (newName.length <= 15)
            _username.value = newName
    }

    fun onRoomCodeChange(code: String) {
        _roomCode.value = code.filter { !it.isWhitespace() }.uppercase()
    }

    fun createRoom() {
        trimUsername()
        val host = username.value.trim()
        if (host.isBlank()) {
            showToast(AppToast.StringResource(R.string.error_create_room))
            return
        }

        viewModelScope.launch {
            runCatching { _roomCode.value = repository.createRoom(host).trim() }
                .onSuccess { connectToRoom(_roomCode.value) }
                .onFailure { showToast(AppToast.Message(it.message.orEmpty())) }
        }
    }

    fun joinRoom() {
        trimUsername()
        val code = roomCode.value.trim()
        val user = username.value.trim()
        if (code.isBlank() || user.isBlank()) {
            showToast(AppToast.StringResource(R.string.error_join_room))
            return
        }

        viewModelScope.launch {
            runCatching { repository.joinRoom(code, user) }
                .onSuccess { connectToRoom(code) }
                .onFailure { showToast(AppToast.Message(it.message.orEmpty())) }
        }
    }

    fun leaveRoom() {
        val code = roomCode.value.trim()
        val user = username.value.trim()
        viewModelScope.launch {
            runCatching { repository.leaveRoom(code, user).also { exitGame() } }
                .onFailure { showToast(AppToast.Message(it.message.orEmpty())) }
        }
    }

    fun exitGame() {
        _roomCode.value = ""
        _uiState.value = GameUiState()
    }

    fun startGame() {
        val currentRoomCode = roomCode.value.trim()
        val currentParticipants = _uiState.value.participants
        if (currentRoomCode.isBlank()) {
            showToast(AppToast.StringResource(R.string.txt_room_code_is_empty))
            return
        }

        viewModelScope.launch {
            val shuffledParticipants = currentParticipants.shuffled()
            repository.updateParticipants(currentRoomCode, shuffledParticipants)
            val deck = DeckGenerator.generateDeck(shuffledParticipants.size)
            setPlayerHands(
                currentRoomCode,
                distributeCards(deck, shuffledParticipants)
            )

            // Calculate initial bid from the deck size
            // Initial bid will be half amount of total points from all decks
            val initialBid = ((((deck.size - 1) / TOTAL_CARDS_IN_ONE_DECK) + 1)
                    * TOTAL_POINTS_IN_ONE_DECK) / 2
            repository.initializeBidding(currentRoomCode, shuffledParticipants, initialBid)
        }
    }

    fun placeBid(amount: Int) {
        val currentState = _uiState.value
        val currentRoomCode = currentState.roomCode
        val currentUser = _username.value

        val activeBidders = currentState.activeBidders
        val nextPlayer = getNextBidder(activeBidders, currentUser)

        viewModelScope.launch {
            repository.placeBid(currentRoomCode, currentUser, amount, nextPlayer)
        }
    }

    fun passBid() {
        val currentState = _uiState.value
        val currentRoomCode = currentState.roomCode
        val currentUser = _username.value

        val activeBidders = currentState.activeBidders
        val remainingBidders = activeBidders - currentUser

        viewModelScope.launch {
            if (remainingBidders.size == 1) {
                val winner = remainingBidders.first()
                if (currentState.bidWinner == null) {
                    repository.placeBid(currentRoomCode, winner, currentState.currentBid, winner)
                }
                repository.updateTurn(currentRoomCode, winner)
                repository.updateState(currentRoomCode, RoomDto.State.TRUMP_SELECTION.name)
            } else {
                val nextPlayer = getNextBidder(activeBidders, currentUser)
                repository.passBid(currentRoomCode, currentUser, nextPlayer)
            }
        }
    }

    fun setTrumpSuitAndPlayer(suit: Suit, friends: List<String>) {
        val roomCode = uiState.value.roomCode
        viewModelScope.launch {
            repository.setTrumpAndFriends(roomCode, suit, friends)
            updateTurn(roomCode, uiState.value.bidWinner.orEmpty())
        }
    }

    fun onCardClicked(card: Card) {
        when {
            // Only select card in non-playing state
            uiState.value.state != RoomDto.State.PLAYING.name ->
                _selectedCard.value = if (_selectedCard.value == card) null else card

            // Playing stage but it is not your turn
            uiState.value.turn != username.value ->
                showToast(AppToast.StringResource(R.string.txt_not_your_turn))

            // Playing stage, your turn but the card is not yet selected
            selectedCard.value != card -> _selectedCard.value = card

            // Playing state, your turn, card selected but not a valid move
            !isValidMove(card) ->
                showToast(AppToast.StringResource(R.string.txt_you_must_follow_suit))

            // If playing card in progress then return
            isPlayingCard -> return

            // Playing stage, your turn, card selected, valid move, so play the card
            else -> {
                playCard(card)
                _selectedCard.value = null
            }
        }
    }

    fun calculateScores(winningCards: Map<String, List<Card>>): Map<String, Int> =
        winningCards.mapValues { (_, cards) ->
            cards.sumOf { it.points() }
        }

    private fun trimUsername() {
        _username.value = _username.value.trim()
    }

    private fun getNextBidder(participants: List<String>, current: String?): String {
        if (participants.isEmpty()) return ""
        val idx = participants.indexOf(current)
        if (idx == -1) return participants.first()
        return participants[(idx + 1) % participants.size]
    }

    private fun connectToRoom(roomCode: String) {
        repository.observeRoom(roomCode) { dto ->
            _uiState.value = dto.toUiState(roomCode)
            if (dto.state == RoomDto.State.NOT_READY.name)
                updateState(roomCode, RoomDto.State.WAITING.name)
        }
    }

    private fun distributeCards(
        deck: List<Card>,
        participants: List<String>
    ): Map<String, List<Card>> = buildMap {
        val cardsPerPlayer = deck.size / participants.size
        participants.forEachIndexed { index, player ->
            val start = index * cardsPerPlayer
            val end = start + cardsPerPlayer
            this[player] = deck.subList(start, end)
                .sortedWith(compareBy({ it.suit }, { it.rank.value }))
        }
    }

    private fun isValidMove(card: Card): Boolean {
        val state = uiState.value
        if (state.currentGame.isEmpty())
            return true
        val leadSuit = state.currentGame.first().suit
        val playerHand = state.playingCards[state.turn] ?: return false
        if (playerHand.any { it.suit == leadSuit })
            return card.suit == leadSuit
        return true
    }

    private fun playCard(card: Card) {
        val currentState = _uiState.value
        val currentRoomCode = currentState.roomCode.trim()
        val currentUser = _username.value

        if (currentState.turn != currentUser)
            return

        val currentHand = currentState.playingCards[currentUser] ?: return
        val newHand = currentHand - card
        val playedCardDto = PlayedCardDto(player = currentUser, card = CardSerializer.toJson(card))

        val newTable = currentState.currentGameWithPlayer.map { (player, pCard) ->
            PlayedCardDto(player, CardSerializer.toJson(pCard))
        } + playedCardDto

        viewModelScope.launch {
            isPlayingCard = true
            val allHands = currentState.playingCards.toMutableMap()
            allHands[currentUser] = newHand
            setPlayerHands(currentRoomCode, allHands)
            setCurrentGameCards(currentRoomCode, newTable)

            if (newTable.size == currentState.participants.size) {
                delay(3000)
                val winner = determineWinner(
                    newTable.map { it.toPlayedCard() },
                    currentState.trumpSuit
                )
                setRoundWinner(currentRoomCode, winner)
                delay(3000)
                setRoundWinner(currentRoomCode, null)

                val cardsOnTable = newTable.map { it.toPlayedCard().second }
                repository.addWinningCards(currentRoomCode, winner, cardsOnTable)

                // Track friend card plays
                trackFriendCards(currentRoomCode, newTable.map { it.toPlayedCard() })

                setCurrentGameCards(currentRoomCode, emptyList())

                if (newHand.isEmpty())
                    updateState(currentRoomCode, RoomDto.State.RESULT.name)
                else
                    updateTurn(currentRoomCode, winner)
            } else {
                val currentIndex = currentState.participants.indexOf(currentUser)
                val nextIndex = (currentIndex + 1) % currentState.participants.size
                val nextPlayer = currentState.participants[nextIndex]
                updateTurn(currentRoomCode, nextPlayer)
            }
            isPlayingCard = false
        }
    }

    private fun determineWinner(
        playedCards: List<Pair<String, Card>>,
        trumpSuitName: String?
    ): String {
        if (playedCards.isEmpty() || trumpSuitName == null)
            return ""

        val trumpSuit = Suit.valueOf(trumpSuitName)
        val leadSuit = playedCards.first().second.suit

        var potentialWinningCards = playedCards.filter { it.second.suit == trumpSuit }
        if (potentialWinningCards.isEmpty()) {
            potentialWinningCards = playedCards.filter { it.second.suit == leadSuit }
        }

        if (potentialWinningCards.isEmpty()) return ""

        val maxRankValue = potentialWinningCards.maxOf { it.second.rank.value }
        val highestCards = potentialWinningCards.filter { it.second.rank.value == maxRankValue }

        return highestCards.last().first
    }

    fun buildTeams(state: GameUiState): Pair<TeamDetails, TeamDetails> {
        val scores = calculateScores(state.winningCards)
        val bidderMembers = mutableSetOf(state.bidWinner.orEmpty())
        bidderMembers.addAll(state.friendCardOwners.values)

        val bidderPlayers = state.participants.filter { it in bidderMembers }.map { name ->
            PlayerDetails(
                name = name,
                score = scores[name] ?: 0,
                cards = state.winningCards[name] ?: emptyList()
            )
        }
        val nonBidderPlayers = state.participants.filter { it !in bidderMembers }.map { name ->
            PlayerDetails(
                name = name,
                score = scores[name] ?: 0,
                cards = state.winningCards[name] ?: emptyList()
            )
        }

        val bidderTeam = TeamDetails(
            name = "Bidder Team",
            score = bidderPlayers.sumOf { it.score },
            players = bidderPlayers
        )
        val nonBidderTeam = TeamDetails(
            name = "Non-Bidder Team",
            score = nonBidderPlayers.sumOf { it.score },
            players = nonBidderPlayers
        )
        return bidderTeam to nonBidderTeam
    }

    private suspend fun trackFriendCards(
        roomCode: String,
        playedCards: List<Pair<String, Card>>
    ) {
        val currentState = _uiState.value
        val friendCards = currentState.friendCards
        if (friendCards.isEmpty()) return

        val playCount = currentState.friendCardPlayCount.toMutableMap()
        val owners = currentState.friendCardOwners.toMutableMap()

        for ((player, card) in playedCards) {
            val cardKey = "${card.suit.symbol()}${card.rank.shortName()}"
            val currentCount = (playCount[cardKey] ?: 0) + 1
            playCount[cardKey] = currentCount

            // Check if this card at this ordinal matches any friend card
            val ordinal = currentCount.toOrdinal()
            val friendCardString = "$cardKey ($ordinal)"
            if (friendCardString in friendCards && friendCardString !in owners) {
                owners[friendCardString] = player
            }
        }

        repository.updateFriendCardTracking(roomCode, playCount, owners)
    }

    private fun Int.toOrdinal(): String = when {
        this % 100 in 11..13 -> "${this}th"
        this % 10 == 1 -> "${this}st"
        this % 10 == 2 -> "${this}nd"
        this % 10 == 3 -> "${this}rd"
        else -> "${this}th"
    }

    //region Repository functions
    private fun updateTurn(roomCode: String, username: String) {
        viewModelScope.launch {
            repository.updateTurn(roomCode.trim(), username)
        }
    }

    private fun updateState(roomCode: String, state: String) {
        viewModelScope.launch {
            repository.updateState(roomCode.trim(), state)
        }
    }

    private fun setPlayerHands(roomCode: String, hands: Map<String, List<Card>>) {
        viewModelScope.launch {
            repository.setPlayerHands(roomCode, hands)
        }
    }

    private fun setCurrentGameCards(roomCode: String, cards: List<PlayedCardDto>) {
        viewModelScope.launch {
            repository.setCurrentGameCards(roomCode.trim(), cards)
        }
    }

    private fun setRoundWinner(roomCode: String, winner: String?) {
        viewModelScope.launch {
            repository.setRoundWinner(roomCode.trim(), winner)
        }
    }
    //endregion
}
