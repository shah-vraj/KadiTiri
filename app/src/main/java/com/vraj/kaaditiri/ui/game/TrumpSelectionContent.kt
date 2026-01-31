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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.DeckGenerator.TOTAL_CARDS_IN_ONE_DECK
import com.vraj.kaaditiri.data.DeckGenerator.TOTAL_POINTS_IN_ONE_DECK
import com.vraj.kaaditiri.domain.model.Rank
import com.vraj.kaaditiri.domain.model.Suit
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.model.GameUiState
import kotlin.math.floor

@Composable
fun TrumpSelectionContent(
    uiState: GameUiState,
    currentUser: String,
    onConfirm: (Suit, List<String>) -> Unit
) {
    val isCurrentUserBidWinner = uiState.bidWinner == currentUser
    var selectedSuit by remember { mutableStateOf(Suit.HEARTS) }

    if (!isCurrentUserBidWinner) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(
                    R.string.txt_waiting_for_to_select_trump_and_friends,
                    uiState.bidWinner ?: "bidWinner"
                ),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    // Determine friend count logic
    val totalPlayers = uiState.participants.size
    val baseFriends = floor(totalPlayers / 2.0).toInt() - 1

    // Bonus Friend Threshold
    val deckCount = ((uiState.playingCards.values.flatten().size - 1) / TOTAL_CARDS_IN_ONE_DECK) + 1
    val highBidThreshold = ((deckCount * TOTAL_POINTS_IN_ONE_DECK) * 0.70).toInt()
    val bonusFriends = if (uiState.currentBid >= highBidThreshold) 1 else 0
    val friendsCount = (baseFriends + bonusFriends).coerceAtMost(totalPlayers - 1)

    // State for friends selection
    val friends = remember {
        mutableStateOf(List(friendsCount) { Triple(Suit.SPADES, Rank.ACE, 1) })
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
            text = stringResource(R.string.txt_select_trump_suit),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Suit Selection
        SuitSelection(
            selectedSuit = selectedSuit,
            onSelectSuit = { selectedSuit = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.txt_select_friends, friendsCount),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Friend Selectors
        friends.value.forEachIndexed { index, selection ->
            FriendSelector(
                index = index,
                selection = selection,
                deckCount = deckCount,
                onUpdate = { newSelection ->
                    val newList = friends.value.toMutableList()
                    newList[index] = newSelection
                    friends.value = newList
                }
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        BaseButton(
            text = stringResource(R.string.txt_start_game),
            backgroundColor = MaterialTheme.colorScheme.primary
        ) {
            val formattedFriends = friends.value.map { (s, r, i) ->
                "${s.symbol()}:${r.value}:${i.toOrdinal()}"
            }
            onConfirm(selectedSuit, formattedFriends)
        }
    }
}

@Composable
fun FriendSelector(
    index: Int,
    selection: Triple<Suit, Rank, Int>,
    deckCount: Int,
    onUpdate: (Triple<Suit, Rank, Int>) -> Unit
) {
    val (suit, rank, instance) = selection

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = stringResource(R.string.txt_friend_nth, index + 1),
                fontWeight = FontWeight.SemiBold
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DropdownSelector(
                    items = Suit.entries,
                    selectedItem = suit,
                    onItemSelected = { onUpdate(selection.copy(first = it)) },
                    itemLabel = { "${it.symbol()} ${it.name}" }
                )

                DropdownSelector(
                    items = Rank.entries,
                    selectedItem = rank,
                    onItemSelected = { onUpdate(selection.copy(second = it)) },
                    itemLabel = { it.shortName() }
                )

                if (deckCount > 1) {
                    DropdownSelector(
                        items = (1..deckCount).toList(),
                        selectedItem = instance,
                        onItemSelected = { onUpdate(selection.copy(third = it)) },
                        itemLabel = { it.toOrdinal() }
                    )
                }
            }
        }
    }
}

@Composable
private fun SuitSelection(
    selectedSuit: Suit,
    onSelectSuit: (Suit) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 8.dp),
        modifier = modifier
    ) {
        items(Suit.entries) { suit ->
            Card(
                onClick = { onSelectSuit(suit) },
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedSuit == suit)
                        MaterialTheme.colorScheme.primary
                    else Color.Transparent
                ),
                modifier = Modifier.size(60.dp, 80.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = suit.symbol(),
                        fontSize = 24.sp,
                        color = suit.color()
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> DropdownSelector(
    items: List<T>,
    selectedItem: T,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    itemLabel: (T) -> String = { it.toString() }
) {
    var isExpanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedButton(onClick = { isExpanded = true }) {
            Text(
                text = itemLabel(selectedItem),
                style = MaterialTheme.typography.labelSmall
            )
            Icon(Icons.Default.ArrowDropDown, null)
        }
        DropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false }
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = itemLabel(item),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    },
                    onClick = {
                        onItemSelected(item)
                        isExpanded = false
                    }
                )
            }
        }
    }
}

// Helper to get ordinal string (1st, 2nd, 3rd, 4th, etc.)
private fun Int.toOrdinal(): String = when {
    this % 100 in 11..13 -> "${this}th"
    this % 10 == 1 -> "${this}st"
    this % 10 == 2 -> "${this}nd"
    this % 10 == 3 -> "${this}rd"
    else -> "${this}th"
}