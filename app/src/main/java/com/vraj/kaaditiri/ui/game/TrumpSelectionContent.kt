package com.vraj.kaaditiri.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.Rank
import com.vraj.kaaditiri.data.models.Suit
import com.vraj.kaaditiri.data.models.User
import com.vraj.kaaditiri.ui.base.KtButton
import com.vraj.kaaditiri.ui.components.SuitPickTile
import com.vraj.kaaditiri.ui.model.FriendCard
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtBorder
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtSurface
import com.vraj.kaaditiri.ui.theme.KtSurface2
import com.vraj.kaaditiri.ui.theme.KtType
import com.vraj.kaaditiri.util.DeckGenerator

@Composable
fun TrumpSelectionContent(
    uiState: GameUiState,
    currentUser: User,
    onConfirm: (Suit, List<String>) -> Unit,
    onError: (Int) -> Unit
) {
    val isCurrentUserBidWinner = uiState.bidWinner == currentUser.userId
    var selectedSuit by remember { mutableStateOf(Suit.HEARTS) }
    val friends = remember(uiState.friendsCount) {
        mutableStateOf(List(uiState.friendsCount) { FriendCard(Suit.HEARTS, Rank.ACE, 1) })
    }

    if (!isCurrentUserBidWinner) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxWidth().padding(24.dp)
        ) {
            Text(
                text = stringResource(
                    R.string.txt_waiting_for_to_select_trump_and_friends,
                    uiState.getBidWinnerName()
                ),
                style = KtType.body,
                color = KtOnBgMuted,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 4.dp, vertical = 12.dp)
    ) {
        Text(
            text = stringResource(
                R.string.txt_bidder,
                uiState.getBidWinnerName()
            ) + " · " + stringResource(R.string.txt_current_bid_label) + " " + uiState.currentBid,
            style = KtType.bodyBold,
            color = KtOnBg,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.txt_select_trump_suit),
            style = KtType.h2,
            color = KtOnBg,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Suit2x2Grid(
            selected = selectedSuit,
            onSelected = {
                selectedSuit = it
                friends.value = friends.value.map { f -> f.copy(suit = it) }
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.txt_select_friends, uiState.friendsCount),
            style = KtType.h3,
            color = KtOnBg
        )

        Spacer(modifier = Modifier.height(10.dp))

        val deckCount = ((uiState.playingCards.values.flatten().size - 1) /
                DeckGenerator.TOTAL_CARDS_IN_ONE_DECK) + 1

        friends.value.forEachIndexed { index, friend ->
            FriendCardRow(
                index = index,
                friend = friend,
                deckCount = deckCount,
                onUpdate = { updated ->
                    friends.value = friends.value.toMutableList().apply { this[index] = updated }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))

        KtButton(
            text = stringResource(R.string.txt_start_round),
            onClick = {
                val formatted = friends.value.map { it.toString() }
                if (formatted.size != formatted.toSet().size) {
                    onError(R.string.error_duplicate_friend_cards)
                    return@KtButton
                }
                onConfirm(selectedSuit, formatted)
            }
        )
    }
}

@Composable
private fun Suit2x2Grid(
    selected: Suit,
    onSelected: (Suit) -> Unit
) {
    val suits = Suit.entries
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        for (rowIdx in 0 until 2) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (colIdx in 0 until 2) {
                    val suit = suits[rowIdx * 2 + colIdx]
                    SuitPickTile(
                        suit = suit,
                        selected = suit == selected,
                        onClick = { onSelected(suit) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FriendCardRow(
    index: Int,
    friend: FriendCard,
    deckCount: Int,
    onUpdate: (FriendCard) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(KtSurface)
            .border(1.dp, KtBorder, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Text(
            text = stringResource(R.string.txt_friend_nth, index + 1),
            style = KtType.caption,
            color = KtOnBgMuted
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DropdownPill(
                items = Suit.entries,
                selected = friend.suit,
                label = { it.symbol() },
                onChange = { onUpdate(friend.copy(suit = it)) },
                modifier = Modifier.weight(1f)
            )
            DropdownPill(
                items = Rank.entries,
                selected = friend.rank,
                label = { it.shortName() },
                onChange = { onUpdate(friend.copy(rank = it)) },
                modifier = Modifier.weight(1f)
            )
            if (deckCount > 1) {
                DropdownPill(
                    items = (1..deckCount).toList(),
                    selected = friend.instance,
                    label = { it.toOrdinal() },
                    onChange = { onUpdate(friend.copy(instance = it)) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun <T> DropdownPill(
    items: List<T>,
    selected: T,
    label: (T) -> String,
    onChange: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(KtSurface2)
                .border(1.dp, KtBorder, RoundedCornerShape(10.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { expanded = true }
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = label(selected),
                style = KtType.bodyBold,
                color = KtOnBg
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                tint = KtOnBgMuted
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(label(item), style = KtType.body, color = KtOnBg) },
                    onClick = {
                        onChange(item)
                        expanded = false
                    }
                )
            }
        }
    }
}

fun Int.toOrdinal(): String = when {
    this % 100 in 11..13 -> "${this}th"
    this % 10 == 1 -> "${this}st"
    this % 10 == 2 -> "${this}nd"
    this % 10 == 3 -> "${this}rd"
    else -> "${this}th"
}
