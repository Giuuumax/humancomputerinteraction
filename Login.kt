package com.example.humancomputerinteraction

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator // NEW
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import android.util.Patterns
import com.example.humancomputerinteraction.ui.theme.AuthRepository
import com.example.humancomputerinteraction.ui.theme.FakeAuthRepository
import com.example.humancomputerinteraction.ui.theme.ResultWrapper
import com.example.humancomputerinteraction.ui.theme.SignUpRequest
import kotlinx.coroutines.launch
val PrimaryBlue = Color(0xFF4285F4)
val LightBackground = Color(0xFFB4B4B4)
val DarkText = Color(0xFF333333)

@Composable
fun SignUpScreen(
    navController: NavController,
    authRepository: AuthRepository = remember { AuthRepository() }
){
    var userName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var confirmPassword by remember { mutableStateOf("") }
    var emailAddress by remember { mutableStateOf("") }
    var isChecked by remember { mutableStateOf(false) }

    var validationError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.25f)
                .align(Alignment.TopCenter),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.INSYNCBLUE),
                contentDescription = "Logo",
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(vertical = 16.dp)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .background(color = LightBackground, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .fillMaxWidth()
                .fillMaxHeight(0.75f)
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {

            Text("Create Your Account", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Text("Or Continue With", fontWeight = FontWeight.SemiBold, color = DarkText, fontSize = 14.sp)
                Spacer(modifier = Modifier.width(16.dp))
                SocialIcon(R.drawable.kotlin)
                Spacer(modifier = Modifier.width(8.dp))
                SocialIcon(R.drawable.kotlin)
                Spacer(modifier = Modifier.width(8.dp))
                SocialIcon(R.drawable.kotlin)
            }
            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                DividerLine()
                Text(" OR ", modifier = Modifier.padding(horizontal = 8.dp), textAlign = TextAlign.Center, color = Color.Gray.copy(alpha = 0.8f), fontSize = 12.sp)
                DividerLine()
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Text Fields
            StyledTextField(value = userName, onValueChange = { userName = it }, placeholderText = "Name")
            Spacer(modifier = Modifier.height(16.dp))
            StyledTextField(value = emailAddress, onValueChange = { emailAddress = it }, placeholderText = "Email Address")
            Spacer(modifier = Modifier.height(16.dp))
            StyledTextField(value = password, onValueChange = { password = it }, placeholderText = "Password", isPassword = true)
            Spacer(modifier = Modifier.height(16.dp))
            StyledTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                placeholderText = "Confirm Password",
                isPassword = true,
                showPassword = showPassword,
                onShowPasswordToggle = { showPassword = it }
            )

            Spacer(modifier = Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isChecked, onCheckedChange = { isChecked = it }, colors = androidx.compose.material3.CheckboxDefaults.colors(checkedColor = PrimaryBlue, uncheckedColor = Color.Gray))
                Text("I agree to the Terms & Conditions", color = DarkText, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    color = Color.Red,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()){
                Button(
                    onClick = {
                        if (isLoading) return@Button

                        validationError = null
                        if (userName.isBlank() || password.isBlank() || emailAddress.isBlank() || confirmPassword.isBlank()) { validationError = "All fields are required."; return@Button }
                        if (!Patterns.EMAIL_ADDRESS.matcher(emailAddress).matches()) { validationError = "Please enter a valid email address."; return@Button }
                        if (password != confirmPassword) { validationError = "Passwords do not match."; return@Button }
                        if (password.length < 8) { validationError = "Password must be at least 8 characters long."; return@Button }
                        if (!isChecked) { validationError = "You must agree to the Terms & Conditions."; return@Button }

                        // --- 3. NETWORK CALL ---
                        isLoading = true // Start loading indicator
                        coroutineScope.launch {
                            val request = SignUpRequest(userName, emailAddress, password)
                            val result = authRepository.register(request)

                            isLoading = false // Stop loading

                            when (result) {
                                is ResultWrapper.Success -> {

                                    navController.navigate("Home")
                                }
                                is ResultWrapper.Error -> {
                                    validationError = result.message
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = Color.White
                    ),
                    enabled = !isLoading, // Disable button while loading
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(52.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Sign Up", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- 8. Login Link ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Already have an account? ", color = DarkText, fontSize = 14.sp)
                TextButton(
                    onClick = { /* Handle click to navigate to Login screen */ },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.defaultMinSize(minWidth = 0.dp, minHeight = 0.dp)
                ) {
                    Text("LOGIN", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- Helper Composables (No changes here, kept them for completeness) ---

@Composable
fun SocialIcon(resourceId: Int) {
    Image(
        painter = painterResource(id = resourceId),
        contentDescription = "Social Icon",
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .clickable {}
            .padding(8.dp)
    )
}

@Composable
fun RowScope.DividerLine() {
    Spacer(
        modifier = Modifier
            .weight(0.4f)
            .height(1.dp)
            .background(Color.LightGray)
    )
}

@Composable
fun StyledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholderText: String,
    isPassword: Boolean = false,
    showPassword: Boolean = false,
    onShowPasswordToggle: (Boolean) -> Unit = {}
) {
    val visualTransformation = when {
        isPassword && !showPassword -> PasswordVisualTransformation()
        else -> VisualTransformation.None
    }

    val trailingIcon = @Composable {
        if (isPassword) {
            val icon = if (showPassword) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
            val description = if (showPassword) "Hide password" else "Show password"

            IconButton(onClick = { onShowPasswordToggle(!showPassword) }) {
                Icon(icon, description, tint = DarkText.copy(alpha = 0.6f))
            }
        }
    }

    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholderText, color = Color.Gray.copy(alpha = 0.8f)) },
        singleLine = true,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = PrimaryBlue,
            unfocusedIndicatorColor = Color.LightGray,
            cursorColor = PrimaryBlue,
            focusedTextColor = DarkText,
            unfocusedTextColor = DarkText,
        ),
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Preview(showBackground = true)
@Composable
fun LoginPreview(){
        SignUpScreen(
            navController = rememberNavController(),
            authRepository = FakeAuthRepository()
        )
    }
