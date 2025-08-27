package com.example.myani.ui.items

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.response.UserSearchCard
import com.example.myani.helper.toggleFollow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun UserCard(user: UserSearchCard, navController: NavController, apolloClient: ApolloClient) {

    var isFollowed by remember { mutableStateOf(user.isFollowing) }


    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = { navController.navigate("profile2/${user.id}") },
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color.Gray),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = user.avatar?.large,
                contentDescription = "${user.name}'s avatar",
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = user.name.toString(),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .align(Alignment.Top)
                    .padding(top = 4.dp)
            )
            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    CoroutineScope(
                        Dispatchers.IO
                    ).launch {
                        if (user.id != null) {
                            if (toggleFollow(
                                    id = user.id, apolloClient = apolloClient
                                )
                            ) {
                                isFollowed != isFollowed
                            }
                        }
                    }
                }, colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFollowed == true) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    contentColor = if (isFollowed == true) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimary
                ), shape = RoundedCornerShape(32.dp)
            ) {
                Text(text = if (isFollowed == true) "Following" else "Follow")
            }
        }
    }
}
