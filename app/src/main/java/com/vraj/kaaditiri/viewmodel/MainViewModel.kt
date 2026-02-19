package com.vraj.kaaditiri.viewmodel

import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.DeckGenerator
import com.vraj.kaaditiri.data.DeckGenerator.TOTAL_CARDS_IN_ONE_DECK
import com.vraj.kaaditiri.data.DeckGenerator.TOTAL_POINTS_IN_ONE_DECK
import com.vraj.kaaditiri.data.User
import com.vraj.kaaditiri.data.models.PlayedCardDto
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.domain.model.Card
import com.vraj.kaaditiri.domain.model.Suit
import com.vraj.kaaditiri.domain.repository.AuthRepository
import com.vraj.kaaditiri.domain.repository.GameRepository
import com.vraj.kaaditiri.domain.repository.SettingsRepository
import com.vraj.kaaditiri.ui.game.toOrdinal
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.ui.model.PlayerDetails
import com.vraj.kaaditiri.ui.model.TeamDetails
import com.vraj.kaaditiri.util.AppToast
import com.vraj.kaaditiri.util.AuthScreenRoute
import com.vraj.kaaditiri.util.CardSerializer
import com.vraj.kaaditiri.util.HomeScreenRoute
import com.vraj.kaaditiri.util.OnboardingScreenRoute
import com.vraj.kaaditiri.util.SplashScreenRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.reflect.KClass

@HiltViewModel
class MainViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val authRepository: AuthRepository,
    private val settingsRepository: SettingsRepository,
    private val firebaseAuth: FirebaseAuth
) : BaseViewModel() {

    private val _startDestination = MutableStateFlow<KClass<*>>(SplashScreenRoute::class)
    val startDestination = _startDestination.asStateFlow()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _username = MutableStateFlow("")
    val username = _username.asStateFlow()

    private val _user = MutableStateFlow(User())
    val user = _user.asStateFlow()

    private val _roomCode = MutableStateFlow("")
    val roomCode = _roomCode.asStateFlow()

    private val _joinedRooms = MutableStateFlow<Map<String, RoomDto>>(emptyMap())
    val joinedRooms = _joinedRooms.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _isShowingOnboardingFromProfile = MutableStateFlow(false)
    val isShowingOnboardingFromProfile = _isShowingOnboardingFromProfile.asStateFlow()

    private val _availableRooms = MutableStateFlow<Map<String, RoomDto>>(emptyMap())
    val filteredAvailableRooms = searchQuery
        .combine(_availableRooms) { query, rooms ->
            if (query.isBlank()) {
                rooms
            } else {
                rooms.filter { (roomCode, room) ->
                    roomCode.contains(query, ignoreCase = true) ||
                            room.toUiState(roomCode).getHostname().contains(query, ignoreCase = true)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    private val _selectedCard = MutableStateFlow<Card?>(null)
    var selectedCard = _selectedCard.asStateFlow()

    var isPlayingCard = false

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        viewModelScope.launch {
            val hasCompletedOnboarding = settingsRepository.hasCompletedOnboarding.first()
            _startDestination.value = if (!hasCompletedOnboarding) {
                OnboardingScreenRoute::class
            } else {
                user?.let { currentUser ->
                    HomeScreenRoute::class.also {
                        loadCurrentUser()
                        observeAvailableRooms(currentUser.uid)
                    }
                } ?: AuthScreenRoute::class
            }
        }
    }

    init {
        firebaseAuth.addAuthStateListener(authStateListener)
    }

    override fun onCleared() {
        super.onCleared()
        firebaseAuth.removeAuthStateListener(authStateListener)
    }

    fun setIsShowingOnboardingFromProfile(isShowingFromProfile: Boolean) {
        _isShowingOnboardingFromProfile.value = isShowingFromProfile
    }

    fun onOnboardingCompleted() {
        viewModelScope.launch {
            settingsRepository.setOnboardingCompleted(true)
        }
    }

    fun onRoomCodeChange(code: String) {
        _roomCode.value = code.filter { !it.isWhitespace() }.uppercase()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query.filter { !it.isWhitespace() }.uppercase()
    }

    fun createRoom() {
        viewModelScope.launch {
            runCatching { _roomCode.value = gameRepository.createRoom(user.value) }
                .onSuccess { connectToRoom(_roomCode.value) }
                .onFailure { onFailure(it) }
        }
    }

    fun joinRoom() {
        val code = roomCode.value.trim()
        if (code.isBlank()) {
            showToast(AppToast.StringResource(R.string.error_join_room))
            return
        }

        viewModelScope.launch {
            runCatching { gameRepository.joinRoom(code, user.value) }
                .onSuccess { connectToRoom(code) }
                .onFailure { onFailure(it) }
        }
    }

    fun leaveRoom() {
        val code = roomCode.value.trim()
        viewModelScope.launch {
            runCatching { gameRepository.leaveRoom(code, user.value.userId).also { exitGame() } }
                .onFailure { onFailure(it) }
        }
    }

    fun removeCurrentRoomListener() {
        exitGame()
        gameRepository.removeCurrentRoomListener()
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
            gameRepository.updateParticipants(currentRoomCode, shuffledParticipants)
            val deck = DeckGenerator.generateDeck(shuffledParticipants.size)
            setPlayerHands(
                currentRoomCode,
                distributeCards(deck, shuffledParticipants.map { it.userId })
            )

            // Calculate initial bid from the deck size
            // Initial bid will be half amount of total points from all decks
            val initialBid = ((((deck.size - 1) / TOTAL_CARDS_IN_ONE_DECK) + 1)
                    * TOTAL_POINTS_IN_ONE_DECK) / 2
            gameRepository.initializeBidding(currentRoomCode, shuffledParticipants, initialBid)
        }
    }

    fun placeBid(amount: Int) {
        val currentState = uiState.value
        val roomCode = currentState.roomCode
        val activeBidders = currentState.activeBidders

        viewModelScope.launch {
            if (activeBidders.size == 1 && activeBidders.first() == user.value.userId) {
                // Last active bidder placing a bid — they auto-win
                gameRepository.placeBid(roomCode, user.value.userId, amount, user.value.userId)
                gameRepository.updateTurn(roomCode, user.value.userId)
                gameRepository.updateState(roomCode, RoomDto.State.TRUMP_SELECTION.name)
            } else {
                val nextPlayer = getNextBidder(activeBidders, user.value.userId)
                gameRepository.placeBid(roomCode, user.value.userId, amount, nextPlayer)
            }
        }
    }

    fun passBid() {
        val currentState = _uiState.value
        val currentRoomCode = currentState.roomCode

        val activeBidders = currentState.activeBidders
        val remainingBidders = activeBidders - user.value.userId

        viewModelScope.launch {
            when {
                // All passed, no one bid → enter voting
                remainingBidders.isEmpty() && currentState.bidWinner == null -> {
                    gameRepository.passBid(currentRoomCode, user.value.userId, "")
                    gameRepository.initializeVoting(currentRoomCode)
                }
                // Last bidder remaining and someone has bid → they win
                remainingBidders.size == 1 && currentState.bidWinner != null -> {
                    val winner = remainingBidders.first()
                    gameRepository.updateTurn(currentRoomCode, winner)
                    gameRepository.updateState(currentRoomCode, RoomDto.State.TRUMP_SELECTION.name)
                }
                // Normal pass: give next player a turn
                else -> {
                    val nextPlayer = getNextBidder(activeBidders, user.value.userId)
                    gameRepository.passBid(currentRoomCode, user.value.userId, nextPlayer)
                }
            }
        }
    }

    fun castVote(vote: String) {
        viewModelScope.launch {
            gameRepository.castReshuffleVote(
                _uiState.value.roomCode,
                user.value.userId,
                vote
            )
        }
    }

    fun setTrumpSuitAndPlayer(suit: Suit, friends: List<String>) {
        val roomCode = uiState.value.roomCode
        viewModelScope.launch {
            gameRepository.setTrumpAndFriends(roomCode, suit, friends)
            updateTurn(roomCode, uiState.value.bidWinner.orEmpty())
        }
    }

    fun onCardClicked(card: Card) {
        when {
            // Only select card in non-playing state
            uiState.value.state != RoomDto.State.PLAYING.name ->
                _selectedCard.value = if (_selectedCard.value == card) null else card

            // Playing stage but it is not your turn
            uiState.value.turn != user.value.userId ->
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

    fun buildTeams(state: GameUiState): Pair<TeamDetails, TeamDetails> {
        val scores = calculateScores(state.winningCards)
        val bidderMembers = mutableSetOf(state.bidWinner.orEmpty())
        bidderMembers.addAll(state.friendCardOwners.values)

        val bidderPlayers = state.participants.filter { it.userId in bidderMembers }.map { user ->
            PlayerDetails(
                name = user.username,
                score = scores[user.userId] ?: 0,
                cards = state.winningCards[user.userId] ?: emptyList()
            )
        }
        val nonBidderPlayers = state.participants.filter { it.userId !in bidderMembers }.map { user ->
            PlayerDetails(
                name = user.username,
                score = scores[user.userId] ?: 0,
                cards = state.winningCards[user.userId] ?: emptyList()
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

    private fun loadCurrentUser() {
        firebaseAuth.currentUser?.let { firebaseUser ->
            viewModelScope.launch {
                authRepository.getUserData(firebaseUser.uid)
                    .collect { result ->
                        result
                            .onSuccess { user -> _user.value = user }
                            .onFailure { onFailure(it) }
                    }
            }
        }
    }

    private fun observeAvailableRooms(userId: String) {
        gameRepository.observeAvailableRooms(userId) { rooms ->
            _availableRooms.value = rooms.sortedDescendingByCreatedTime()
        }
        gameRepository.observeJoinedRooms(userId) { rooms ->
            _joinedRooms.value = rooms.sortedDescendingByCreatedTime()
        }
    }

    private fun getNextBidder(participants: List<String>, current: String?): String {
        if (participants.isEmpty()) return ""
        val idx = participants.indexOf(current)
        if (idx == -1) return participants.first()
        return participants[(idx + 1) % participants.size]
    }

    private fun connectToRoom(roomCode: String) {
        gameRepository.observeRoom(roomCode) { dto ->
            _uiState.value = dto.toUiState(roomCode)
            if (dto.state == RoomDto.State.NOT_READY.name)
                updateState(roomCode, RoomDto.State.WAITING.name)
            if (dto.state == RoomDto.State.VOTING.name)
                resolveVotingIfComplete(roomCode, dto)
        }
    }

    private fun resolveVotingIfComplete(roomCode: String, dto: RoomDto) {
        val participantIds = dto.participants.map { it.userId }
        if (dto.reshuffleVotes.size < participantIds.size) return
        // Only the host resolves to avoid race conditions
        if (dto.host != user.value.userId) return

        val anyWantsToBid = dto.reshuffleVotes.values.any { it == VOTE_BID }

        viewModelScope.launch {
            if (anyWantsToBid) {
                // Re-enter bidding with same cards
                gameRepository.initializeBidding(roomCode, dto.participants, dto.currentBid)
            } else {
                // All voted reshuffle: re-deal cards, then re-enter bidding
                val deck = DeckGenerator.generateDeck(dto.participants.size)
                val hands = distributeCards(deck, dto.participants.map { it.userId })
                gameRepository.setPlayerHands(roomCode, hands)
                val initialBid = ((((deck.size - 1) / TOTAL_CARDS_IN_ONE_DECK) + 1)
                        * TOTAL_POINTS_IN_ONE_DECK) / 2
                gameRepository.initializeBidding(roomCode, dto.participants, initialBid)
            }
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

        if (currentState.turn != user.value.userId)
            return

        val currentHand = currentState.playingCards[user.value.userId] ?: return
        val newHand = currentHand - card
        val playedCardDto = PlayedCardDto(player = user.value.userId, card = CardSerializer.toJson(card))

        val newTable = currentState.currentGameWithPlayer.map { (player, pCard) ->
            PlayedCardDto(player, CardSerializer.toJson(pCard))
        } + playedCardDto

        viewModelScope.launch {
            isPlayingCard = true
            val allHands = currentState.playingCards.toMutableMap()
            allHands[user.value.userId] = newHand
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
                gameRepository.addWinningCards(currentRoomCode, winner, cardsOnTable)

                // Track friend card plays
                trackFriendCards(currentRoomCode, newTable.map { it.toPlayedCard() })

                setCurrentGameCards(currentRoomCode, emptyList())

                if (newHand.isEmpty())
                    updateState(currentRoomCode, RoomDto.State.RESULT.name)
                else
                    updateTurn(currentRoomCode, winner)
            } else {
                val participantIds = currentState.participants.map { it.userId }
                val currentIndex = participantIds.indexOf(user.value.userId)
                val nextIndex = (currentIndex + 1) % participantIds.size
                val nextPlayer = participantIds[nextIndex]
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

        gameRepository.updateFriendCardTracking(roomCode, playCount, owners)
    }

    private fun onFailure(throwable: Throwable) {
        showToast(AppToast.Message(throwable.message ?: "An unknown error occurred"))
    }

    private fun Map<String, RoomDto>.sortedDescendingByCreatedTime() = entries
        .sortedByDescending { it.value.createdAt }
        .associate { it.toPair() }

    //region Repository functions
    private fun placeBid(roomCode: String, userId: String, bidAmount: Int, nextPlayer: String) {
        viewModelScope.launch {
            gameRepository.placeBid(roomCode, userId, bidAmount, nextPlayer)
        }
    }

    private fun updateTurn(roomCode: String, userId: String) {
        viewModelScope.launch {
            gameRepository.updateTurn(roomCode, userId)
        }
    }

    private fun updateState(roomCode: String, state: String) {
        viewModelScope.launch {
            gameRepository.updateState(roomCode, state)
        }
    }

    private fun setPlayerHands(roomCode: String, hands: Map<String, List<Card>>) {
        viewModelScope.launch {
            gameRepository.setPlayerHands(roomCode, hands)
        }
    }

    private fun setCurrentGameCards(roomCode: String, cards: List<PlayedCardDto>) {
        viewModelScope.launch {
            gameRepository.setCurrentGameCards(roomCode, cards)
        }
    }

    private fun setRoundWinner(roomCode: String, winner: String?) {
        viewModelScope.launch {
            gameRepository.setRoundWinner(roomCode, winner)
        }
    }
    //endregion

    companion object {
        const val VOTE_RESHUFFLE = "RESHUFFLE"
        const val VOTE_BID = "BID"
    }
}
