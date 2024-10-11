package com.example.myani.ui.animelist


import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.user.datastore.UserViewModel
import com.example.myani.data.user.query.updateViewer
import com.example.myani.data.user.tokenmanage.TokenViewModel
import com.example.myani.ui.theme.isDark
import com.example.myani.utils.ContextUtils.openActionView
import com.example.myani.utils.MYANI_AUTH_URL

@Composable
fun LoginView(
    tokenViewModel: TokenViewModel = TokenViewModel(LocalContext.current),
    userViewmodel: UserViewModel,
    navHostController: NavHostController,
    apolloClient: ApolloClient
) {

    val context = LocalContext.current

    var accessToken by remember { mutableStateOf(TextFieldValue()) }


    Surface(
        modifier = Modifier.fillMaxSize(),
        color = isDark().background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Please Log In To View Your List",
                style = MaterialTheme.typography.h4,
                color = isDark().tertiaryContainer,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { context.openActionView(MYANI_AUTH_URL) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4285F4)
                ),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("Login", fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))

            TextField(
                value = accessToken,
                onValueChange = { accessToken = it },
                label = { "Enter Access Token" },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1

            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (accessToken.text.isNotBlank()) {
                        updateViewer(accessToken.text,
                            userViewmodel,
                            context,
                            tokenViewModel,
                            apolloClient
                        )

                        Toast.makeText(context,"Please restart the app to apply changes", Toast.LENGTH_LONG).show()

                        // Navigate to the home screen
                        navHostController.navigate("home")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4285F4)
                ),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("Submit Access Token", fontSize = 18.sp)
            }
        }
    }

}
