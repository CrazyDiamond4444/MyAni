package com.example.myani.data.converter

import com.example.GetCharacterWithIdQuery
import com.example.myani.data.response.CharacterImage
import com.example.myani.data.response.CharacterName
import com.example.myani.data.response.Date
import com.example.myani.data.response.MediaNode
import com.example.myani.data.response.Title

fun GetCharacterWithIdQuery.Data.convert(): com.example.myani.data.response.Character {
    return com.example.myani.data.response.Character(
        age = this.Character?.age,
        id = this.Character?.id,
        bloodType = this.Character?.bloodType,
        description = this.Character?.description,
        birthday = Date(
            day = this.Character?.dateOfBirth?.day ?: 0,
            month = this.Character?.dateOfBirth?.month ?: 0,
            year = this.Character?.dateOfBirth?.year ?: 0
        ),
        gender = this.Character?.gender,
        isFavourite = this.Character?.isFavourite,
        isFavouriteBlocked = this.Character?.isFavouriteBlocked,
        siteUrl = this.Character?.siteUrl,
        favourites = this.Character?.favourites,
        modNotes = this.Character?.modNotes,
        name = CharacterName(
            full = this.Character?.name?.full,
            native = this.Character?.name?.native,
            userPreferred = this.Character?.name?.userPreferred,
        ),
        image = CharacterImage(
            medium = this.Character?.image?.medium,
            large = this.Character?.image?.large,
        ),
        media = this.Character?.media?.nodes?.filterNotNull()?.map {
            MediaNode(
                id = it.id,
                Title(
                    romaji = it.title?.romaji,
                    english = it.title?.english,
                    native = it.title?.native,
                    userPreferred = it.title?.userPreferred,
                ),
                com.example.myani.data.response.CoverImage(
                    extraLarge = it.coverImage?.extraLarge,
                    large = it.coverImage?.large,
                    medium = it.coverImage?.medium,
                    color = it.coverImage?.color,
                ),
                averageScore = it.averageScore ?: 0,
                isAdult = it.isAdult == true,
                format = it.format?.name,
                meanScore = it.meanScore ?: 0,
            )

        } ?: listOf()
    )
}
