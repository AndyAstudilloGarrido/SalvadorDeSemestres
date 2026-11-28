package com.example.salvadordesemestres.vistas.vistas;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.salvadordesemestres.R;
import com.example.salvadordesemestres.vistas.db.UsuarioContract;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Activity que permite registrar nuevas cuentas de usuario,
 * realizando una inserción en la base de datos local SQLite.
 * @param Ninguno
 * @return void no retorna nada
 * @throws Exception no cuenta con exceptiones controladas.
 */
public class RegistroDeUsuarios extends AppCompatActivity {
    private FirebaseAuth mAuth;
    EditText etNombreUsuario;
    EditText etGmail;
    EditText etContrasena;
    EditText etTelefono;
    Button btnRegistrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registro_de_usuarios);
        mAuth = FirebaseAuth.getInstance();
        getWindow().setFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE, android.view.WindowManager.LayoutParams.FLAG_SECURE);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etNombreUsuario = findViewById(R.id.NombreUsuario);
        etGmail = findViewById(R.id.Gmail);
        etContrasena = findViewById(R.id.Contrasena);
        etTelefono = findViewById(R.id.Telefono);
        btnRegistrar = findViewById(R.id.btnRegistrar);

        /**
         * Captura los datos ingresados y realiza un Insert a SQLite.
         * @param v La vista que fue pulsada
         * @return void No retorna ningún valor.
         * @throws Posible error interno si el correo ya existe
         */
        btnRegistrar.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                String nombre = etNombreUsuario.getText().toString().trim();
                String correo = etGmail.getText().toString().trim();
                String contrasena = etContrasena.getText().toString().trim();
                String telefono = etTelefono.getText().toString().trim();

                if (nombre.isEmpty() || correo.isEmpty() || contrasena.isEmpty() || telefono.isEmpty()){
                    Toast.makeText(RegistroDeUsuarios.this, "Por favor, completar todos los campos", Toast.LENGTH_SHORT).show();
                    return;
                }

                mAuth.createUserWithEmailAndPassword(correo, contrasena)
                        .addOnCompleteListener(RegistroDeUsuarios.this, task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(RegistroDeUsuarios.this, "Registrado con exito", Toast.LENGTH_SHORT).show();

                                com.example.salvadordesemestres.vistas.db.UsuarioDbHelper dbHelper = new com.example.salvadordesemestres.vistas.db.UsuarioDbHelper(RegistroDeUsuarios.this);
                                android.database.sqlite.SQLiteDatabase db = dbHelper.getWritableDatabase();
                                String claveEncriptada = com.example.salvadordesemestres.vistas.db.UsuarioDbHelper.encriptarPBKDF2(contrasena);

                                android.content.ContentValues values = new android.content.ContentValues();
                                values.put(UsuarioContract.UsuarioEntry.COLUMN_NOMBRE, nombre);
                                values.put(UsuarioContract.UsuarioEntry.COLUMN_CORREO, correo);
                                values.put(UsuarioContract.UsuarioEntry.COLUMN_CONTRASENA, claveEncriptada);
                                values.put(UsuarioContract.UsuarioEntry.CLUMN_TELEFONO, telefono);

                                db.insert(UsuarioContract.UsuarioEntry.TABLE_NAME, null, values);
                                db.close();

                                Intent intent = new Intent(RegistroDeUsuarios.this, InicioDeSesion.class);
                                startActivity(intent);
                                finish();
                            } else {
                                String errorMsg = task.getException() != null ? task.getException().getMessage() : "Error en registro";
                                Toast.makeText(RegistroDeUsuarios.this, "Error Firebase: " + errorMsg, Toast.LENGTH_LONG).show();
                            }
                        });

            }
        });
    }
}