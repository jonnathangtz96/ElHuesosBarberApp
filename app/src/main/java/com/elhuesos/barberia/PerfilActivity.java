package com.elhuesos.barberia;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class PerfilActivity extends AppCompatActivity {

    private TextView txtNombre, txtCorreo, txtContador;
    private Button btnCerrarSesion, btnRegresar;
    private DatabaseReference db;
    private FirebaseAuth mAuth;
    private String idUsuarioActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        // 1. Inicializar Firebase
        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() != null) {
            idUsuarioActual = mAuth.getCurrentUser().getUid();
        } else {
            finish();
            return;
        }
        db = FirebaseDatabase.getInstance().getReference();

        // 2. Vincular vistas
        txtNombre = findViewById(R.id.txtNombrePerfil);
        txtCorreo = findViewById(R.id.txtCorreoPerfil);
        txtContador = findViewById(R.id.txtContadorCitas);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnRegresar = findViewById(R.id.btnRegresarPerfil);

        // 3. Cargar datos del perfil
        obtenerDatosUsuario();

        // 4. Botón Regresar
        btnRegresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Regresa a la pantalla anterior
            }
        });

        // 5. Botón Cerrar Sesión
        btnCerrarSesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mAuth.signOut();
                Toast.makeText(PerfilActivity.this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void obtenerDatosUsuario() {
        // Obtener nombre y correo del nodo Usuarios
        db.child("Usuarios").child(idUsuarioActual).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String nombre = snapshot.child("nombre").getValue(String.class);
                    String correo = snapshot.child("correo").getValue(String.class);
                    txtNombre.setText(nombre);
                    txtCorreo.setText(correo);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // Obtener contador de citas (opcional: filtrar por estado 'completada')
        db.child("Citas").orderByChild("idUsuario").equalTo(idUsuarioActual)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        long totalCitas = snapshot.getChildrenCount();
                        txtContador.setText(String.valueOf(totalCitas));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }
}