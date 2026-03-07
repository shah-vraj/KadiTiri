# KadiTiri (કાડી તીરી) 🃏

KadiTiri is a traditional, strategic trick-taking card game popular in the Gujarat region of India. This Android application brings the authentic multiplayer experience to mobile, featuring real-time gameplay, dynamic deck scaling, and hidden-team mechanics.

## 🎮 Game Overview

KadiTiri is a point-based bidding game played with 4 or more players. It is unique due to its scaling deck system and "hidden friend" mechanic where teammates are revealed only during gameplay.

### Key Rules & Mechanics:
- **Dynamic Decks:** The game scales automatically—1 deck for every 4 players. Lowest cards (2s) are removed to ensure even distribution.
- **Point System:** 
  - **5s:** 5 points
  - **10s, J, Q, K, A:** 10 points
  - **3 of Spades (The "Kadi Tiri"):** 30 points (The most valuable card!)
  - Total points per deck: 250.
- **Bidding:** Players bid on the total points they expect to win. The highest bidder chooses the **Trump Suit** and calls out "Friends" by naming specific card instances (e.g., "The 2nd Ace of Spades").
- **Hidden Teams:** Teams are split into the Bidder's Team and the Opponents. Teammates remain unknown until their called "Friend" card is played.
- **Winning Logic:** The Bidder's team must meet or surpass their bid to win; otherwise, the opponents claim victory.

## 🚀 Features

- **Real-time Multiplayer:** Powered by Firebase Realtime Database for low-latency synchronization.
- **Dynamic Scaling:** Logic to handle 4 to 12+ players with multiple deck distributions.
- **Voice Communications:** Integrated Text-to-Speech (TTS) for in-game localized phrases.
- **Multi-language Support:** Supports English, Gujarati, and Hindi.
- **In-App Updates:** Ensures all players are on the same version using Google Play's Immediate Update API.
- **State Management:** Robust handling of game states (Bidding -> Trump Selection -> Playing -> Results).

## 🛠 Tech Stack

- **UI:** Jetpack Compose (100% Declarative UI)
- **Language:** Kotlin
- **Architecture:** MVVM with Clean Architecture principles
- **Dependency Injection:** Hilt
- **Backend:** Firebase (Auth, Realtime Database, Analytics, Crashlytics)
- **Local Storage:** DataStore (Preferences)
- **Concurrency:** Kotlin Coroutines & Flow

## 📸 Screenshots

<div align="center">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/1Onboarding1.png" width=248 height=550 title="Onboarding 1" alt="Onboarding 1">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/2Onboarding2.png" width=248 height=550 title="Onboarding 2" alt="Onboarding 2">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/3Onboarding3.png" width=248 height=550 title="Onboarding 3" alt="Onboarding 3">
</div>
<br>

<div align="center">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/4Onboarding4.png" width=248 height=550 title="Onboarding 4" alt="Onboarding 4">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/5Onboarding5.png" width=248 height=550 title="Onboarding 5" alt="Onboarding 5">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/6Onboarding6.png" width=248 height=550 title="Onboarding 6" alt="Onboarding 6">
</div>
<br>

<div align="center">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/7LoginScreen.png" width=248 height=550 title="Login Screen" alt="Login Screen">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/8HomeScreen.png" width=248 height=550 title="Home Screen" alt="Home Screen">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/9HistoryScreen.png" width=248 height=550 title="History Screen" alt="History Screen">
</div>
<br>

<div align="center">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/10ProfileScreen.png" width=248 height=550 title="Profile Screen" alt="Profile Screen">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/11CreateRoom.png" width=248 height=550 title="Create Room" alt="Create Room">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/12WaitingLobby.png" width=248 height=550 title="Waiting Lobby" alt="Waiting Lobby">
</div>
<br>

<div align="center">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/13BiddingScreen.png" width=248 height=550 title="Bidding Screen" alt="Bidding Screen">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/14BidPlaced.png" width=248 height=550 title="Bid Placed" alt="Bid Placed">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/15BidPassed.png" width=248 height=550 title="Bid Passed" alt="Bid Passed">
</div>
<br>

<div align="center">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/16TrumpSelection.png" width=248 height=550 title="Trump Selection" alt="Trump Selection">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/17TableContentMyTurn.png" width=248 height=550 title="Table Content My Turn" alt="Table Content My Turn">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/18TableContentOtherTurn.png" width=248 height=550 title="Table Content Other Turn" alt="Table Content Other Turn">
</div>

<div align="center">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/19tableContentWinnerOverlay.png" width=248 height=550 title="Winner Overlay" alt="Winner Overlay">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/20VoiceComms.png" width=248 height=550 title="Voice Communications" alt="Voice Communications">
  <img src="https://github.com/shah-vraj/KadiTiri/raw/master/assets/21ResultsScreen.png" width=248 height=550 title="Results Screen" alt="Results Screen">
</div>
