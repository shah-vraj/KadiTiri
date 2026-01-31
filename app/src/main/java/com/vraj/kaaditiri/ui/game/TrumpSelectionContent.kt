package com.vraj.kaaditiri.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vraj.kaaditiri.domain.model.Rank
import com.vraj.kaaditiri.domain.model.Suit
import com.vraj.kaaditiri.ui.model.GameUiState

@Composable
fun TrumpSelectionContent(
    uiState: GameUiState,
    currentUser: String,
    onConfirm: (Suit, List<String>) -> Unit
) {
    val isCurrentUserBidWinner = uiState.bidWinner == currentUser

    if (!isCurrentUserBidWinner) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Waiting for ${uiState.bidWinner} to select trump and friends...",
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    var selectedSuit by remember { mutableStateOf(Suit.HEARTS) }

    // Determine friend count logic
    // 2 decks if participants >= 5
    // If 1 deck: 1 friend.
    // If 2 decks:
    //    Bid < 320 -> 2 friends
    //    Bid >= 320 -> 3 friends
    val isDoubleDeck = uiState.participants.size >= 5
    val friendsCount = if (!isDoubleDeck) {
        1
    } else {
        if (uiState.currentBid >= 320) 3 else 2
    }

    // State for friends selection
    // List of Triple(Suit, Rank, InstanceIndex 1 or 2)
    val friends = remember {
        mutableStateOf(List(friendsCount) { Triple(Suit.SPADES, Rank.KING, 1) })
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "Select Trump Suit",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Suit Selection
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(Suit.entries) { suit ->
                val isSelected = selectedSuit == suit
                Card(
                    onClick = { selectedSuit = suit },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                    ),
                    modifier = Modifier.size(60.dp, 80.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(suit.symbol(), fontSize = 24.sp, color = suit.color())
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Select Friends ($friendsCount)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Friend Selectors
        friends.value.forEachIndexed { index, selection ->
            FriendSelector(
                index = index,
                selection = selection,
                isDoubleDeck = isDoubleDeck,
                onUpdate = { newSelection ->
                    val newList = friends.value.toMutableList()
                    newList[index] = newSelection
                    friends.value = newList
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                val formattedFriends = friends.value.map { (s, r, i) ->
                    "${s.name}:${r.name}:$i"
                }
                onConfirm(selectedSuit, formattedFriends)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Start Game")
        }
    }
}

@Composable
fun FriendSelector(
    index: Int,
    selection: Triple<Suit, Rank, Int>,
    isDoubleDeck: Boolean,
    onUpdate: (Triple<Suit, Rank, Int>) -> Unit
) {
    var suitExpanded by remember { mutableStateOf(false) }
    var rankExpanded by remember { mutableStateOf(false) }
    var instanceExpanded by remember { mutableStateOf(false) }

    val (suit, rank, instance) = selection

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text("Friend ${index + 1}", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Suit Dropdown
                Box {
                    OutlinedButton(onClick = { suitExpanded = true }) {
                        Text(
                            text = "${suit.symbol()} ${suit.name}",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Icon(Icons.Default.ArrowDropDown, null)
                    }
                    DropdownMenu(
                        expanded = suitExpanded,
                        onDismissRequest = { suitExpanded = false }) {
                        Suit.entries.forEach { s ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${s.symbol()} ${s.name}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                },
                                onClick = {
                                    onUpdate(selection.copy(first = s))
                                    suitExpanded = false
                                }
                            )
                        }
                    }
                }

                // Rank Dropdown
                Box {
                    OutlinedButton(onClick = { rankExpanded = true }) {
                        Text(
                            text = rank.shortName(),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Icon(Icons.Default.ArrowDropDown, null)
                    }
                    DropdownMenu(
                        expanded = rankExpanded,
                        onDismissRequest = { rankExpanded = false }) {
                        Rank.entries.forEach { r ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = r.name,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                onClick = {
                                    onUpdate(selection.copy(second = r))
                                    rankExpanded = false
                                }
                            )
                        }
                    }
                }

                // Instance Dropdown (if double deck)
                if (isDoubleDeck) {
                    Box {
                        OutlinedButton(onClick = { instanceExpanded = true }) {
                            Text(
                                text = if (instance == 1) "1st" else "2nd",
                                style = MaterialTheme.typography.labelSmall
                            )
                            Icon(Icons.Default.ArrowDropDown, null)
                        }
                        DropdownMenu(
                            expanded = instanceExpanded,
                            onDismissRequest = { instanceExpanded = false }) {
                            listOf(1, 2).forEach { i ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (i == 1) "1st" else "2nd",
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                    onClick = {
                                        onUpdate(selection.copy(third = i))
                                        instanceExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}