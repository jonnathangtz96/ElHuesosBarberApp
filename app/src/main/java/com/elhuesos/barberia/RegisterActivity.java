package com.elhuesos.barberia;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private FirebaseAuth autenticacion;
    private DatabaseReference baseDeDatos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        autenticacion = FirebaseAuth.getInstance();
        baseDeDatos = FirebaseDatabase.getInstance().getReference();

        EditText campoNombre = findViewById(R.id.nombreRegistro); // Nuevo campo
        EditText campoCorreo = findViewById(R.id.correoRegistro);
        EditText campoContrasena = findViewById(R.id.contrasenaRegistro);
        EditText campoConfirmar = findViewById(R.id.confirmarRegistro);
        Button botonRegistrar = findViewById(R.id.botonRegistrarFinal);
        TextView textoIrAlLogin = findViewById(R.id.textoRegresarLogin);

        botonRegistrar.setOnClickListener(v -> {
            String nombre = campoNombre.getText().toString().trim();
            String correo = campoCorreo.getText().toString().trim();
            String contrasena = campoContrasena.getText().toString().trim();
            String confirmar = campoConfirmar.getText().toString().trim();

            if (nombre.isEmpty() || correo.isEmpty() || contrasena.isEmpty() || confirmar.isEmpty()) {
                Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show();
            } else if (!contrasena.equals(confirmar)) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
            } else {
                crearCuenta(nombre, correo, contrasena);
            }
        });

        textoIrAlLogin.setOnClickListener(v -> finish());
    }

    private void crearCuenta(String nombre, String correo, String contrasena) {
        autenticacion.createUserWithEmailAndPassword(correo, contrasena)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        String idUsuario = autenticacion.getCurrentUser().getUid();

                        // Lógica para asignar ROL automáticamente
                        String rolParaAsignar = "cliente";
                        if (correo.equalsIgnoreCase("jonnathan.gtz96@gmail.com")) {
                            rolParaAsignar = "admin";
                        }

                        // Guardamos los datos en la Realtime Database
                        Map<String, Object> mapaUsuario = new HashMap<>();
                        mapaUsuario.put("nombre", nombre);
                        mapaUsuario.put("correo", correo);
                        mapaUsuario.put("rol", rolParaAsignar);
                        mapaUsuario.put("uid", idUsuario);

                        baseDeDatos.child("Usuarios").child(idUsuario).setValue(mapaUsuario)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(this, "Usuario registrado con éxito", Toast.LENGTH_SHORT).show();
                                    finish();
                                });
                    } else {
                        Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}