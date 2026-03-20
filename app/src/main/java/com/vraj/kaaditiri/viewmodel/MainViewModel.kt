package com.vraj.kaaditiri.viewmodel

import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.DeckGenerator
import com.vraj.kaaditiri.data.models.Card
import com.vraj.kaaditiri.data.models.Communication
import com.vraj.kaaditiri.data.models.PlayedCardDto
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.data.models.Suit
import com.vraj.kaaditiri.data.models.User
import com.vraj.kaaditiri.di.MainDispatcher
import com.vraj.kaaditiri.domain.factory.CommFactory
import com.vraj.kaaditiri.domain.factory.CommStringFactory
import com.vraj.kaaditiri.domain.repository.AuthRepository
import com.vraj.kaaditiri.domain.repository.GameRepository
import com.vraj.kaaditiri.domain.repository.SettingsRepository
import com.vraj.kaaditiri.ui.game.toOrdinal
import com.vraj.kaaditiri.ui.home.HomeScreenType
import com.vraj.kaaditiri.ui.home.HomeScreenType.AvailableRooms
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.ui.model.TeamDetails
import com.vraj.kaaditiri.util.AppToast
import com.vraj.kaaditiri.util.AuthScreenRoute
import com.vraj.kaaditiri.util.CardSerializer
import com.vraj.kaaditiri.util.HomeScreenRoute
import com.vraj.kaaditiri.util.InternetNotAvailableRoute
import com.vraj.kaaditiri.util.NetworkHelper
import com.vraj.kaaditiri.util.OnboardingScreenRoute
import com.vraj.kaaditiri.util.SplashScreenRoute
import com.vraj.kaaditiri.util.TextToSpeechHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.reflect.KClass
import kotlin.time.Instant

@HiltViewModel
class MainViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val authRepository: AuthRepository,
    private val settingsRepository: SettingsRepository,
    @param:MainDispatcher val mainDispatcher: CoroutineDispatcher,
    private val textToSpeechHelper: TextToSpeechHelper,
    private val networkHelper: NetworkHelper,
    private val commFactory: CommFactory
) : BaseViewModel(settingsRepository, textToSpeechHelper) {

    private val _startDestination = MutableStateFlow<KClass<*>>(SplashScreenRoute::class)
    val startDestination = _startDestination.asStateFlow()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _username = MutableStateFlow("")
    val username = _username.asStateFlow()

    private val _user = MutableStateFlow(User())
    val user = _user.asStateFlow()

    private val _joinedRooms = MutableStateFlow<Map<String, RoomDto>>(emptyMap())
    val joinedRooms = _joinedRooms.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _isShowingOnboardingFromProfile = MutableStateFlow(false)
    val isShowingOnboardingFromProfile = _isShowingOnboardingFromProfile.asStateFlow()

    private val _isFloatingButtonExtended = MutableStateFlow(false)
    val isFloatingButtonExtended = _isFloatingButtonExtended.asStateFlow()

    private val _isShowingCommsDialog = MutableStateFlow(false)
    val isShowingCommsDialog = _isShowingCommsDialog.asStateFlow()

    private val _currentHomeScreenType = MutableStateFlow<HomeScreenType>(AvailableRooms)
    val currentHomeScreenType = _currentHomeScreenType.asStateFlow()

    private val _availableRooms = MutableStateFlow<Map<String, RoomDto>>(emptyMap())
    val filteredAvailableRooms = searchQuery
        .combine(_availableRooms) { query, rooms ->
            if (query.isBlank()) {
                rooms
            } else {
                rooms.filter { (roomCode, room) ->
                    roomCode.contains(query, ignoreCase = true) ||
                            room.toUiState(roomCode).getHostname()
                                .contains(query, ignoreCase = true)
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

    private val commStringFactory: CommStringFactory
        get() {
            val type = when (voiceLanguage.value) {
                "gu" -> CommFactory.Type.Gujarati
                "hi" -> CommFactory.Type.Hindi
                "en-GB" -> CommFactory.Type.EnglishUK
                else -> CommFactory.Type.EnglishUS
            }
            return commFactory.getCommStringFactory(type)
        }

    val gameCommunications = voiceLanguage.map {
        commStringFactory.getStrings()
    }

    var isPlayingCard = false
    private var floatingButtonExpandJob: Job? = null

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        viewModelScope.launch {
            val hasCompletedOnboarding = settingsRepository.hasCompletedOnboarding.first()
            _startDestination.value = if (!networkHelper.isNetworkAvailable()) {
                InternetNotAvailableRoute::class
            } else if (!hasCompletedOnboarding) {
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
        authRepository.addAuthStateListener(authStateListener)
    }

    override fun onCleared() {
        super.onCleared()
        authRepository.removeAuthStateListener(authStateListener)
        textToSpeechHelper.release()
    }

    fun addTextToSpeechInitListener(listener: () -> Unit) {
        textToSpeechHelper.addInitListener(listener)
    }

    fun setIsShowingOnboardingFromProfile(isShowingFromProfile: Boolean) {
        _isShowingOnboardingFromProfile.value = isShowingFromProfile
    }

    fun onOnboardingCompleted() {
        viewModelScope.launch {
            settingsRepository.setOnboardingCompleted(true)
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query.filter { !it.isWhitespace() }.uppercase()
    }

    fun createRoom() {
        viewModelScope.launch {
            runCatchingWithProcessing { gameRepository.createRoom(user.value) }
                .onSuccess { connectToRoom(it) }
        }
    }

    fun joinRoom(roomCode: String) {
        viewModelScope.launch {
            runCatchingWithProcessing { gameRepository.joinRoom(roomCode, user.value) }
                .onSuccess { connectToRoom(roomCode) }
        }
    }

    fun leaveRoom(roomCode: String) {
        viewModelScope.launch {
            runCatchingWithProcessing { gameRepository.leaveRoom(roomCode, user.value.userId) }
                .also { exitGame() }
        }
    }

    fun removeCurrentRoomListener() {
        gameRepository.removeRoomListener()
        exitGame()
    }

    fun exitGame() {
        _uiState.value = GameUiState()
    }

    fun startGame() {
        viewModelScope.launch {
            val uiState = _uiState.value
            val shuffledParticipants = uiState.participants.shuffled()
            val participantsSize = shuffledParticipants.size
            val deck = DeckGenerator.generateDeck(participantsSize)
            val initialBid = DeckGenerator.getInitialBid(participantsSize)
            val playerHands = distributeCards(deck, shuffledParticipants.map { it.userId })
            runCatchingWithProcessing {
                with(gameRepository) {
                    updateParticipants(uiState.roomCode, shuffledParticipants)
                    setPlayerHands(uiState.roomCode, playerHands)
                    initializeBidding(uiState.roomCode, shuffledParticipants, initialBid)
                }
            }
        }
    }

    fun placeBid(amount: Int) {
        viewModelScope.launch {
            val roomCode = uiState.value.roomCode
            val isCurrentUserOnlyBidder = uiState.value.activeBidders.let { activeBidders ->
                activeBidders.size == 1 && activeBidders.first() == user.value.userId
            }
            runCatchingWithProcessing {
                with(gameRepository) {
                    placeBid(roomCode, user.value.userId, amount)
                    if (isCurrentUserOnlyBidder) {
                        updateTurn(roomCode, user.value.userId)
                        updateState(roomCode, RoomDto.State.TRUMP_SELECTION.name)
                    }
                }
            }
        }
    }

    fun passBid() {
        viewModelScope.launch {
            val currentRoomCode = uiState.value.roomCode
            val remainingBidders = uiState.value.activeBidders - user.value.userId
            val didAllPassedWithoutBidding =
                remainingBidders.isEmpty() && uiState.value.bidWinner == null
            val didAllPassedWithOneBidding =
                remainingBidders.size == 1 && uiState.value.bidWinner != null

            runCatchingWithProcessing {
                with(gameRepository) {
                    when {
                        didAllPassedWithoutBidding -> {
                            passBid(currentRoomCode, user.value.userId)
                            initializeVoting(currentRoomCode)
                        }

                        didAllPassedWithOneBidding -> {
                            updateTurn(currentRoomCode, remainingBidders.first())
                            updateState(currentRoomCode, RoomDto.State.TRUMP_SELECTION.name)
                        }

                        else -> passBid(currentRoomCode, user.value.userId)
                    }
                }
            }
        }
    }

    fun castVote(vote: String) {
        val state = uiState.value
        viewModelScope.launch {
            runCatchingWithProcessing {
                gameRepository.castReshuffleVote(state.roomCode, user.value.userId, vote)
                if (uiState.value.reshuffleVotes.size == state.participants.size)
                    resolveVoting()
            }
        }
    }

    fun setTrumpSuitAndPlayer(suit: Suit, friends: List<String>) {
        viewModelScope.launch {
            runCatchingWithProcessing {
                gameRepository.setTrumpAndFriends(uiState.value.roomCode, suit, friends)
            }
        }
    }

    fun onCardClicked(card: Card) {
        val isInPlayingState = uiState.value.state == RoomDto.State.PLAYING.name
        val isCurrentUserTurn = uiState.value.turn == user.value.userId
        val isCardAlreadySelected = selectedCard.value == card
        when {
            isInPlayingState.not() ->
                _selectedCard.value = if (_selectedCard.value == card) null else card

            isCurrentUserTurn.not() ->
                showToast(AppToast.StringResource(R.string.txt_not_your_turn))

            isCardAlreadySelected.not() -> _selectedCard.value = card

            !isValidMove(card) ->
                showToast(AppToast.StringResource(R.string.txt_you_must_follow_suit))

            isPlayingCard -> return

            else -> {
                playCard(card)
                _selectedCard.value = null
            }
        }
    }

    fun getCurrentUserScore(): Int = uiState.value.winningCards
        .getOrDefault(user.value.userId, emptyList())
        .sumOf { it.points() }

    fun buildTeams(state: GameUiState): Pair<TeamDetails, TeamDetails> {
        val biddingPlayers = state.getBiddingTeamPlayers()
        val nonBiddingPlayers = state.getNonBiddingTeamPlayers()
        return TeamDetails(
            GameUiState.BIDDER_TEAM,
            biddingPlayers.sumOf { it.score },
            biddingPlayers
        ) to TeamDetails(
            GameUiState.NON_BIDDER_TEAM,
            nonBiddingPlayers.sumOf { it.score },
            nonBiddingPlayers
        )
    }

    fun startFloatingButtonExpandJob() {
        floatingButtonExpandJob?.cancel()
        floatingButtonExpandJob = viewModelScope.launch(mainDispatcher) {
            _isFloatingButtonExtended.value = true
            delay(3000)
            _isFloatingButtonExtended.value = false
        }
    }

    fun shouldShowCommsDialog(isShowing: Boolean) {
        _isShowingCommsDialog.value = isShowing
    }

    fun sendCommunication(message: String) {
        viewModelScope.launch {
            val communication = Communication(
                senderId = user.value.userId,
                message = message,
                voiceLanguage = voiceLanguage.value,
                voiceName = voiceName.value,
                languageCode = languageCode,
                countryCode = countryCode
            )
            if (uiState.value.currentCommunication == null) {
                runSendCommunicationJob(communication)
                return@launch
            }

            var retryCount = 0
            var didSendInRetry = false
            while (retryCount <= 3) {
                delay(2000)
                if (uiState.value.currentCommunication == null) {
                    runSendCommunicationJob(communication)
                    didSendInRetry = true
                    break
                }
                retryCount++
            }
            if (didSendInRetry.not())
                runSendCommunicationJob(communication)
        }
    }

    fun speak(communication: Communication) {
        viewModelScope.launch {
            with(textToSpeechHelper) {
                if (communication.senderId != user.value.userId) {
                    communication.let {
                        setLanguageAndVoice(
                            voiceLanguage = it.voiceLanguage,
                            voiceName = it.voiceName,
                            languageCode = it.languageCode,
                            countryCode = it.countryCode
                        )
                    }
                    delay(300)
                }

                speak(communication.message)

                if (communication.senderId != user.value.userId) {
                    setLanguageAndVoice(
                        voiceLanguage = voiceLanguage.value,
                        voiceName = voiceName.value,
                        languageCode = languageCode,
                        countryCode = countryCode
                    )
                }
            }
        }
    }

    fun setCurrentHomeScreenType(type: HomeScreenType) {
        _currentHomeScreenType.value = type
    }

    private fun setLanguageAndVoice(
        voiceLanguage: String,
        voiceName: String,
        languageCode: String,
        countryCode: String
    ) {
        with(textToSpeechHelper) {
            getVoices(languageCode, countryCode)
                .firstOrNull { it.name == voiceName }
                ?.let {
                    setLanguage(voiceLanguage)
                    setVoice(it)
                }
        }
    }

    private suspend fun runSendCommunicationJob(communication: Communication?) {
        gameRepository.sendCommunication(uiState.value.roomCode, communication)
        delay(3500)
        gameRepository.sendCommunication(uiState.value.roomCode, null)
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            authRepository.getUserData()
                .collect { result ->
                    result
                        .onSuccess { user -> _user.value = user }
                        .onFailure { onFailure(it) }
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

    private fun connectToRoom(roomCode: String) {
        viewModelScope.launch {
            gameRepository.observeRoom(roomCode)
                .collect { result ->
                    result
                        .onSuccess { dto -> onObserveRoomSuccess(roomCode, dto) }
                        .onFailure {
                            removeCurrentRoomListener()
                            onFailure(it)
                        }
                        .also { endProcessing() }
                }
        }
    }

    private fun resolveVoting() {
        val state = uiState.value
        val participantsId = state.participants.map { it.userId }
        val bidVotes = state.reshuffleVotes.filter { it.value == VOTE_BID }
        viewModelScope.launch {
            runCatchingWithProcessing {
                with(gameRepository) {
                    when {
                        bidVotes.isEmpty() -> {
                            val deck = DeckGenerator.generateDeck(participantsId.size)
                            val playerHands = distributeCards(deck, participantsId)
                            setPlayerHands(state.roomCode, playerHands)
                            initializeBidding(state.roomCode, state.participants, state.currentBid)
                        }

                        bidVotes.size == 1 -> {
                            val winnerId = bidVotes.keys.first()
                            placeBid(state.roomCode, winnerId, state.currentBid)
                            updateTurn(state.roomCode, winnerId)
                            updateState(state.roomCode, RoomDto.State.TRUMP_SELECTION.name)
                        }

                        else ->
                            initializeBidding(state.roomCode, state.participants, state.currentBid)
                    }
                }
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
        val state = uiState.value
        if (state.turn != user.value.userId)
            return

        viewModelScope.launch {
            runCatchingWithProcessing {
                with(gameRepository) {
                    isPlayingCard = true
                    val newHand = removeCardFromPlayerHand(card)
                    val newTable = addCardToCurrentTable(card)

                    if (newTable.size == state.participants.size) {
                        delay(3000)
                        val winner = determineWinner(newTable)

                        delay(3000)
                        setRoundWinner(state.roomCode, null)

                        val cardsOnTable = newTable.map { it.toPlayedCard().second }
                        addWinningCards(state.roomCode, winner, cardsOnTable)
                        trackFriendCards(state.roomCode, newTable.map { it.toPlayedCard() })

                        setCurrentGameCards(state.roomCode, emptyList())

                        if (newHand.isEmpty())
                            updateState(state.roomCode, RoomDto.State.RESULT.name)
                        else
                            updateTurn(state.roomCode, winner)
                    } else {
                        val participantIds = state.participants.map { it.userId }
                        val currentIndex = participantIds.indexOf(user.value.userId)
                        val nextIndex = (currentIndex + 1) % participantIds.size
                        updateTurn(state.roomCode, participantIds[nextIndex])
                    }
                    isPlayingCard = false
                }
            }.onFailure { isPlayingCard = false }
        }
    }

    private suspend fun trackFriendCards(
        roomCode: String,
        playedCards: List<Pair<String, Card>>
    ) {
        val state = uiState.value
        val friendCards = state.friendCards
        if (friendCards.isEmpty())
            return

        val playCount = state.friendCardPlayCount.toMutableMap()
        val owners = state.friendCardOwners.toMutableMap()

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

    private fun Map<String, RoomDto>.sortedDescendingByCreatedTime() = entries
        .sortedByDescending { Instant.parse(it.value.createdAt) }
        .associate { it.toPair() }

    private fun onObserveRoomSuccess(roomCode: String, roomDto: RoomDto) {
        _uiState.value = roomDto.toUiState(roomCode)
    }

    private suspend fun removeCardFromPlayerHand(card: Card): List<Card> {
        val state = uiState.value
        val currentHand = state.playingCards[user.value.userId]
            ?: return emptyList()
        val newHand = currentHand - card
        val allHands = state.playingCards.toMutableMap()
        allHands[user.value.userId] = newHand
        gameRepository.setPlayerHands(state.roomCode, allHands)
        return newHand
    }

    private suspend fun addCardToCurrentTable(card: Card): List<PlayedCardDto> {
        val state = uiState.value
        val newTable = buildList {
            val currentCards = state.currentGameWithPlayer.map { (player, pCard) ->
                PlayedCardDto(player, CardSerializer.toJson(pCard))
            }
            addAll(currentCards)
            add(PlayedCardDto(user.value.userId, CardSerializer.toJson(card)))
        }
        gameRepository.setCurrentGameCards(state.roomCode, newTable)
        return newTable
    }

    private suspend fun determineWinner(table: List<PlayedCardDto>): String {
        val state = uiState.value
        val playedCards = table.map { it.toPlayedCard() }
        val trumpSuit = state.trumpSuit?.let { Suit.valueOf(it) } ?: return ""

        val leadSuit = playedCards.first().second.suit
        var potentialWinningCards = playedCards.filter { it.second.suit == trumpSuit }
        if (potentialWinningCards.isEmpty())
            potentialWinningCards = playedCards.filter { it.second.suit == leadSuit }

        if (potentialWinningCards.isEmpty())
            return ""
        val maxRankValue = potentialWinningCards.maxOf { it.second.rank.value }
        val highestCards = potentialWinningCards.filter { it.second.rank.value == maxRankValue }

        val winner = highestCards.last().first
        gameRepository.setRoundWinner(state.roomCode, winner)
        return winner
    }

    private suspend inline fun <T> runCatchingWithProcessing(
        block: suspend () -> T
    ): Result<T> {
        startProcessing()
        return runCatching { block() }
            .onFailure { onFailure(it) }
            .also { endProcessing() }
    }

    private fun startProcessing() {
        if (uiState.value.isProcessing)
            return
        _uiState.update { it.copy(isProcessing = true) }
    }

    private fun endProcessing() {
        if (!uiState.value.isProcessing)
            return
        _uiState.update { it.copy(isProcessing = false) }
    }

    companion object {
        const val VOTE_RESHUFFLE = "RESHUFFLE"
        const val VOTE_BID = "BID"
    }
}
