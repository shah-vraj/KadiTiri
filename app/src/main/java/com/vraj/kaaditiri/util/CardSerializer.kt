package com.vraj.kaaditiri.util

import com.google.gson.Gson
import com.vraj.kaaditiri.domain.model.Card

object CardSerializer {
    private val gson = Gson()

    fun toJson(card: Card): String = gson.toJson(card)

    fun fromJson(json: String): Card = gson.fromJson(json, Card::class.java)

    fun toJsonList(cards: List<Card>): List<String> =
        cards.map { toJson(it) }

    fun fromJsonList(jsonList: List<String>): List<Card> =
        jsonList.map { fromJson(it) }
}