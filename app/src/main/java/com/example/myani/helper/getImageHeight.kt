import android.content.Context
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult

suspend fun getImageHeightFromUrl(context: Context, imageUrl: String): Int? {
    return try {
        // Create an image loader instance
        val loader = ImageLoader(context)

        // Build the image request
        val request = ImageRequest.Builder(context)
            .data(imageUrl)
            .build()

        // Execute the request and get the result
        val result = (loader.execute(request) as? SuccessResult)?.drawable

        // Return the image height
        result?.intrinsicHeight
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
