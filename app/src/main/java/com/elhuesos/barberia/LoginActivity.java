package com.elhuesos.barberia;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private boolean contrasenaVisible = false;
    private FirebaseAuth autenticacion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inicializar Firebase
        autenticacion = FirebaseAuth.getInstance();

        // Vincular elementos del diseño
        EditText campoCorreo = findViewById(R.id.correoLogin);
        EditText campoContrasena = findViewById(R.id.contrasenaLogin);
        Button botonEntrar = findViewById(R.id.botonEntrar);
        ImageButton botonVerPass = findViewById(R.id.botonVerContrasena);
        TextView textoRegistro = findViewById(R.id.textoIrARegistro);

        // Lógica para mostrar u ocultar la contraseña
        botonVerPass.setOnClickListener(v -> {
            if (contrasenaVisible) {
                campoContrasena.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                botonVerPass.setImageResource(android.R.drawable.ic_menu_view);
            } else {
                campoContrasena.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                botonVerPass.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
            }
            contrasenaVisible = !contrasenaVisible;
            campoContrasena.setSelection(campoContrasena.length());
        });

        // Botón para entrar
        botonEntrar.setOnClickListener(v -> {
            String correo = campoCorreo.getText().toString().trim();
            String contrasena = campoContrasena.getText().toString().trim();

            if (correo.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Por favor, ingresa tu correo y contraseña", Toast.LENGTH_SHORT).show();
            } else {
                iniciarSesion(correo, contrasena);
            }
        });

        // Ir a la pantalla de Registro
        textoRegistro.setOnClickListener(v -> {
            Intent intento = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intento);
        });
    }

    private void iniciarSesion(String correo, String contrasena) {
        autenticacion.signInWithEmailAndPassword(correo, contrasena)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Verificamos si es el administrador
                        if (correo.equals("jonnathan.gtz96@gmail.com")) {
                            Toast.makeText(this, "Acceso concedido: Administrador", Toast.LENGTH_SHORT).show();
                            Intent intentoAdmin = new Intent(LoginActivity.this, AdminActivity.class);
                            startActivity(intentoAdmin);
                        } else {
                            Toast.makeText(this, "¡Bienvenido a El Huesos!", Toast.LENGTH_SHORT).show();
                            Intent intentoCliente = new Intent(LoginActivity.this, HomeActivity.class);
                            startActivity(intentoCliente);
                        }
                        finish(); // Cerramos el login
                    } else {
                        String mensajeError = "Error: Datos incorrectos";
                        if (task.getException() != null) {
                            mensajeError = "Error: " + task.getException().getMessage();
                        }
                        Toast.makeText(this, mensajeError, Toast.LENGTH_LONG).show();
                    }
                });
    }
}