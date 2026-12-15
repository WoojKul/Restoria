package com.example.restoria.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.restoria.R
import com.example.restoria.auth.LoginState
import com.example.restoria.ui.components.AuthBottomLink
import com.example.restoria.ui.components.AuthTextField
import com.example.restoria.ui.components.FormErrorText
import com.example.restoria.ui.components.GradientButton
import com.example.restoria.ui.components.authBackground
import com.example.restoria.ui.theme.RestoriaTheme
import com.example.restoria.ui.theme.Turquoise

@Composable
fun LoginScreen(
    state: LoginState = LoginState(),
    onEmailChange: (String) -> Unit = {},
    onPasswordChange: (String) -> Unit = {},
    onLoginClick: () -> Unit = {},
    onRegisterClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .authBackground()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(96.dp))

        Image(
            painter = painterResource(R.drawable.ic_logo),
            contentDescription = "Logo Restoria",
            modifier = Modifier.size(110.dp)
        )

        Text(
            text = "Witaj ponownie",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp, bottom = 36.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            AuthTextField(
                value = state.email,
                onValueChange = onEmailChange,
                placeholder = "example@example.com",
                leadingIcon = Icons.Filled.Email,
                keyboardType = KeyboardType.Email,
                error = state.emailError
            )
            AuthTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                placeholder = "Hasło",
                leadingIcon = Icons.Filled.Lock,
                isPassword = true,
                error = state.passwordError
            )
        }

        Spacer(Modifier.height(48.dp))

        FormErrorText(state.formError, Modifier.padding(bottom = 8.dp))


        GradientButton(
            text = "Zaloguj się",
            onClick = onLoginClick,
            loading = state.loading
        )

        Spacer(Modifier.height(10.dp))

        AuthBottomLink(
            question = "Nie masz konta?",
            action = "Zarejestruj się",
            onClick = onRegisterClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun LoginScreenPreview() {
    RestoriaTheme { LoginScreen() }
}