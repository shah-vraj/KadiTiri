package com.vraj.kaaditiri.domain.factory

interface CommFactory {

    sealed interface Type {
        data object EnglishUS : Type
        data object EnglishUK : Type
        data object Gujarati : Type
        data object Hindi : Type
    }

    fun getCommStringFactory(type: Type): CommStringFactory
}