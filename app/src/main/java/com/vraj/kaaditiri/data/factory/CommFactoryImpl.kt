package com.vraj.kaaditiri.data.factory

import com.vraj.kaaditiri.domain.factory.CommFactory
import com.vraj.kaaditiri.domain.factory.CommFactory.Type
import com.vraj.kaaditiri.domain.factory.CommStringFactory

class CommFactoryImpl : CommFactory {

    override fun getCommStringFactory(type: Type): CommStringFactory = when (type) {
        is Type.EnglishUS -> EnglishUSCommFactory.instance
        is Type.EnglishUK -> EnglishUKCommFactory.instance
        is Type.Gujarati -> GujaratiCommFactory.instance
        is Type.Hindi -> HindiCommFactory.instance
    }
}
