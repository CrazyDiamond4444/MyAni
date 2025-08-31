package com.example.myani.data.genrebanners

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.example.SearchAllGenreBannerQuery
import com.example.myani.data.user.datastore.UserPreferencesRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

data class Media(
    val title: Title,
    val bannerImage: String?
)

data class Title(
    val userPreferred: String
)

@HiltWorker
class UpdateGenre @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val apolloClient: ApolloClient
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result = coroutineScope {
        try {
            val response = apolloClient.query(SearchAllGenreBannerQuery()).execute()
            val usedTitles = mutableSetOf<String>()

            println("response: ${response.data}")
            println("exception: ${response.errors} " +
                    "${response.exception}")

            var action = ""
            var adventure = ""
            var comedy = ""
            var drama = ""
            var ecchi = ""
            var fantasy = ""
            var hentai = ""
            var horror = ""
            var mahouShoujo = ""
            var mecha = ""
            var music = ""
            var mystery = ""
            var psychological = ""
            var romance = ""
            var sciFi = ""
            var sliceOfLife = ""
            var sports = ""
            var supernatural = ""
            var thriller = ""

            // Action
            for (mediaItem in response.data?.ACTION?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    action = mediaItem.bannerImage
                    break
                }
            }

            // Adventure
            for (mediaItem in response.data?.ADVENTURE?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    adventure = mediaItem.bannerImage
                    break
                }
            }

            // Comedy
            for (mediaItem in response.data?.COMEDY?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    comedy = mediaItem.bannerImage
                    break
                }
            }

            // Drama
            for (mediaItem in response.data?.DRAMA?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    drama = mediaItem.bannerImage
                    break
                }
            }

            // Ecchi
            for (mediaItem in response.data?.ECCHI?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    ecchi = mediaItem.bannerImage
                    break
                }
            }

            // Fantasy
            for (mediaItem in response.data?.FANTASY?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    fantasy = mediaItem.bannerImage
                    break
                }
            }

            // Hentai
            for (mediaItem in response.data?.HENTAI?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    hentai = mediaItem.bannerImage
                    break
                }
            }

            // Horror
            for (mediaItem in response.data?.HORROR?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    horror = mediaItem.bannerImage
                    break
                }
            }

            // Mahou Shoujo
            for (mediaItem in response.data?.MAHOU_SHOUJO?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    mahouShoujo = mediaItem.bannerImage
                    break
                }
            }

            // Mecha
            for (mediaItem in response.data?.MECHA?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    mecha = mediaItem.bannerImage
                    break
                }
            }

            // Music
            for (mediaItem in response.data?.MUSIC?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    music = mediaItem.bannerImage
                    break
                }
            }

            // Mystery
            for (mediaItem in response.data?.MYSTERY?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    mystery = mediaItem.bannerImage
                    break
                }
            }

            // Psychological
            for (mediaItem in response.data?.PSYCHOLOGICAL?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    psychological = mediaItem.bannerImage
                    break
                }
            }

            // Romance
            for (mediaItem in response.data?.ROMANCE?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    romance = mediaItem.bannerImage
                    break
                }
            }

            // Sci-Fi
            for (mediaItem in response.data?.SCI_FI?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    sciFi = mediaItem.bannerImage
                    break
                }
            }

            // Slice of Life
            for (mediaItem in response.data?.SLICE_OF_LIFE?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    sliceOfLife = mediaItem.bannerImage
                    break
                }
            }

            // Sports
            for (mediaItem in response.data?.SPORTS?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    sports = mediaItem.bannerImage
                    break
                }
            }

            // Supernatural
            for (mediaItem in response.data?.SUPERNATURAL?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    supernatural = mediaItem.bannerImage
                    break
                }
            }

            // Thriller
            for (mediaItem in response.data?.THRILLER?.media.orEmpty()) {
                if (mediaItem?.bannerImage?.isNotEmpty() == true && !usedTitles.contains(mediaItem.bannerImage)) {
                    usedTitles.add(mediaItem.bannerImage)
                    thriller = mediaItem.bannerImage
                    break
                }
            }

            userPreferencesRepository.saveGenre(
                com.example.myani.data.user.datastore.Genre(
                    action = action,
                    adventure = adventure,
                    comedy = comedy,
                    drama = drama,
                    ecchi = ecchi,
                    fantasy = fantasy,
                    hentai = hentai,
                    horror = horror,
                    mahouShoujo = mahouShoujo,
                    mecha = mecha,
                    music = music,
                    mystery = mystery,
                    psychological = psychological,
                    romance = romance,
                    sciFi = sciFi,
                    sliceOfLife = sliceOfLife,
                    sports = sports,
                    supernatural = supernatural,
                    thriller = thriller
                )
            )
            Result.success()
        } catch (e: Exception) {
            Log.e("UpdateGenre", "Error executing monthly task", e)
            Result.failure()
        }
    }
}
