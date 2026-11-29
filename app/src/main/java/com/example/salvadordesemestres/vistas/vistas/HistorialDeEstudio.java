package com.example.salvadordesemestres.vistas.vistas;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.salvadordesemestres.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * Activity que muestra el historial de sesiones leyéndolas en tiempo real desde Firebase Realtime Database.
 * @param Ninguno
 * @return no retorna nada
 * @throws Exception no cuenta con exceptiones controladas.
 */
public class HistorialDeEstudio extends AppCompatActivity {

    TableLayout tablaHistorial;
    Button btnVolver;

    private DatabaseReference mDatabase;
    private ValueEventListener mValueEventListener;

    /**
     * inicializa la interfaz gráfica del historial y realiza la lectura en tiempo real desde Firebase.
     * @param savedInstanceState estado guardado de la instancia previa.
     * @return void no retorna valor alguno.
     * @throws no cuenta con exceptiones controladas.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_historial_de_estudio);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tablaHistorial = findViewById(R.id.tableHistorial);
        btnVolver = findViewById(R.id.btnVolverHistorial);

        android.content.SharedPreferences preferencias = getSharedPreferences("MisSesiones", MODE_PRIVATE);
        String correoActual = preferencias.getString("correoUsuario", "");

        mDatabase = FirebaseDatabase.getInstance("https://salvadordesemestres-9d9fb-default-rtdb.firebaseio.com").getReference("sesiones");

        mValueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                limpiarTabla();

                int contador = 1;
                for (DataSnapshot childSnapshot : snapshot.getChildren()) {
                    SesionEstudio sesion = childSnapshot.getValue(SesionEstudio.class);

                    if (sesion != null && sesion.getCorreoUsuario() != null) {
                        if (sesion.getCorreoUsuario().equalsIgnoreCase(correoActual)) {
                            agregarFila(String.valueOf(contador), sesion.getTema(), sesion.getDescripcion(), sesion.getTiempo());
                            contador++;
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(HistorialDeEstudio.this, "Error Nube: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };

        mDatabase.addValueEventListener(mValueEventListener);

        /**
         * cierra la pantalla del historial y nos regresa al cronometro de estudio.
         * @param v la vista (botón) que fue pulsado
         * @return void no retorna valor alguno
         * @throws no cuenta con exceptiones controladas
         */
        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    /**
     * desregistra el listener de Firebase al detener la actividad para no gastar memoria.
     * @return void no retorna valor alguno.
     * @throws no cuenta con exceptiones controladas.
     */
    @Override
    protected void onStop() {
        super.onStop();
        if (mDatabase != null && mValueEventListener != null) {
            mDatabase.removeEventListener(mValueEventListener);
        }
    }

    /**
     * remueve las filas antiguas de la tabla para refrescar los datos sin duplicarlos.
     * @return void no retorna valor alguno.
     * @throws no cuenta with exceptiones controladas.
     */
    private void limpiarTabla() {
        int childCount = tablaHistorial.getChildCount();
        if (childCount > 1) {
            tablaHistorial.removeViews(1, childCount - 1);
        }
    }

    /**
     * genera un cuadro de texto (celda) con bordes y formato para la tabla.
     * @param texto el texto que mostrará la celda.
     * @return TextView retorna la celda configurada.
     * @throws no cuenta con exceptiones controladas.
     */
    private TextView crearCelda(String texto) {
        TextView celda = new TextView(this);
        celda.setText(texto);
        celda.setTextColor(Color.parseColor("#333333"));
        celda.setPadding(8, 8, 8, 8);
        celda.setGravity(Gravity.CENTER);
        celda.setBackgroundColor(Color.parseColor("#FFFFFF"));

        TableRow.LayoutParams params = new TableRow.LayoutParams(
                TableRow.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(1, 1, 1, 1);
        celda.setLayoutParams(params);

        return celda;
    }

    /**
     * crea una nueva fila y agrega las celdas de id, ramo, descripcion y tiempo.
     * @param id identificador numérico de la fila, (ramo) tema estudiado, (descripcion) nota de aprendizaje ingresada por el usuario
     * (tiempo) tiempo que duró la sesión.
     * @return void no retorna valor alguno.
     * @throws no cuenta con exceptiones controladas.
     */
    private void agregarFila(String id, String ramo, String descripcion, String tiempo) {
        TableRow nuevaFila = new TableRow(this);
        nuevaFila.setBackgroundColor(Color.WHITE);

        nuevaFila.addView(crearCelda(id));
        nuevaFila.addView(crearCelda(ramo));
        nuevaFila.addView(crearCelda(descripcion));
        nuevaFila.addView(crearCelda(tiempo));

        tablaHistorial.addView(nuevaFila);
    }
}