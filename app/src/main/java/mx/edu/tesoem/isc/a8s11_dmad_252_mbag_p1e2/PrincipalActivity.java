package mx.edu.tesoem.isc.a8s11_dmad_252_mbag_p1e2;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class PrincipalActivity extends AppCompatActivity {
    ArrayList<String> datos = null;
    EditText txtnombre, txtcorreo, txtedad;
    GridView gvdatos;
    ArrayAdapter<String> adaptador;
    private int posicionSeleccionada = -1;
    private boolean modoEdicion = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_principal);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        txtnombre = findViewById(R.id.txtnombre);
        txtcorreo = findViewById(R.id.txtcorreo);
        txtedad = findViewById(R.id.txtedad);
        gvdatos = findViewById(R.id.gvdatos);


        bloquearCampos();

        inicializarDatos();
        configurarGridView();
    }

    private void bloquearCampos() {
        txtnombre.setEnabled(false);
        txtcorreo.setEnabled(false);
        txtedad.setEnabled(false);


        txtnombre.setBackgroundColor(getResources().getColor(android.R.color.holo_blue_light));
        txtcorreo.setBackgroundColor(getResources().getColor(android.R.color.holo_blue_light));
        txtedad.setBackgroundColor(getResources().getColor(android.R.color.holo_blue_light));
    }

    private void habilitarCampos() {
        txtnombre.setEnabled(true);
        txtcorreo.setEnabled(true);
        txtedad.setEnabled(true);


        txtnombre.setBackgroundColor(getResources().getColor(android.R.color.white));
        txtcorreo.setBackgroundColor(getResources().getColor(android.R.color.white));
        txtedad.setBackgroundColor(getResources().getColor(android.R.color.white));
    }

    private void limpiarCampos() {
        txtnombre.setText("");
        txtcorreo.setText("");
        txtedad.setText("");
    }

    private void inicializarDatos() {
        if(datos == null) {
            datos = new ArrayList<>();
            cargarInfo();
            if(datos.size() == 3) {
                Toast.makeText(this, "NO hay Datos", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Datos cargados", Toast.LENGTH_LONG).show();
            }
        }

        adaptador = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, datos);
        gvdatos.setAdapter(adaptador);
    }

    private void configurarGridView() {
        gvdatos.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position > 2 && position % 3 == 0) {
                    posicionSeleccionada = position;

                    String nombre = datos.get(position);
                    String edad = datos.get(position + 1);
                    String correo = datos.get(position + 2);

                    if (!txtnombre.isEnabled()) {
                        txtnombre.setText(nombre);
                        txtedad.setText(edad);
                        txtcorreo.setText(correo);
                    }

                    Toast.makeText(PrincipalActivity.this,
                            "Registro seleccionado: " + nombre, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    public void btnNuevo(View v) {

        habilitarCampos();
        limpiarCampos();
        modoEdicion = false;
        posicionSeleccionada = -1;
        Toast.makeText(this, "Usar el botón Grabar para Guardar.", Toast.LENGTH_SHORT).show();
    }

    public void btnEditar(View v) {
        if (posicionSeleccionada == -1) {
            Toast.makeText(this, "Selecciona un registro para Editar", Toast.LENGTH_SHORT).show();
            return;
        }

        habilitarCampos();
        modoEdicion = true;

        Toast.makeText(this, "Usar el botón Grabar para Guardar cambios.", Toast.LENGTH_SHORT).show();
    }

    public void btnEliminar(View v) {
        if (posicionSeleccionada == -1) {
            Toast.makeText(this, "Seleccione un registro para Eliminar", Toast.LENGTH_SHORT).show();
            return;
        }

        // Crear un diálogo de confirmación
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirmar eliminación");
        builder.setMessage("¿Deseas Eliminar este registro?");

        builder.setPositiveButton("Sí", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                datos.remove(posicionSeleccionada + 2);
                datos.remove(posicionSeleccionada + 1);
                datos.remove(posicionSeleccionada);

                ArchivoTXT info = new ArchivoTXT();
                if(info.EscribirArchivo(PrincipalActivity.this, datos)) {
                    adaptador.notifyDataSetChanged();
                    posicionSeleccionada = -1;
                    limpiarCampos();
                    bloquearCampos();
                    Toast.makeText(PrincipalActivity.this, "Registro Eliminado", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(PrincipalActivity.this, "Error al Eliminar el registro", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        builder.show();
    }

    public void btnGrabar(View v) {
        if (!txtnombre.isEnabled()) {
            Toast.makeText(this, "Deberas seleccionar los botones 'Nuevo' o 'Editar' primero", Toast.LENGTH_SHORT).show();
            return;
        }

        String nombre = txtnombre.getText().toString().trim();
        String edad = txtedad.getText().toString().trim();
        String correo = txtcorreo.getText().toString().trim();

        if (nombre.isEmpty() || edad.isEmpty() || correo.isEmpty()) {
            Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        ArchivoTXT info = new ArchivoTXT();
        boolean exito = false;

        if (modoEdicion && posicionSeleccionada != -1) {
            datos.set(posicionSeleccionada, nombre);
            datos.set(posicionSeleccionada + 1, edad);
            datos.set(posicionSeleccionada + 2, correo);

            exito = info.EscribirArchivo(this, datos);

            if (exito) {
                Toast.makeText(this, "Registro editado ", Toast.LENGTH_SHORT).show();
                Log.d("Informacion", "Registro editado: " + datos);
            } else {
                Toast.makeText(this, "Error al editar el registro", Toast.LENGTH_SHORT).show();
            }
        } else {
            datos.add(nombre);
            datos.add(edad);
            datos.add(correo);

            exito = info.EscribirArchivo(this, datos);

            if (exito) {
                Toast.makeText(this, "Nuevo registro agregado", Toast.LENGTH_SHORT).show();
                Log.d("Informacion", "Contenido: " + datos);
            } else {
                Toast.makeText(this, "Error al guardar el registro", Toast.LENGTH_LONG).show();
            }
        }

        if (exito) {
            adaptador.notifyDataSetChanged();
            bloquearCampos();
            limpiarCampos();
            posicionSeleccionada = -1;
            modoEdicion = false;
        }
    }

    public void cargarInfo() {
        ArchivoTXT info = new ArchivoTXT();
        if(info.LeerArchivo(this)) {
            if(info.getDatos().size() > 0) {
                datos = info.getDatos();
            }
        } else {
            datos = new ArrayList<>();
            datos.add("Nombre");
            datos.add("Edad");
            datos.add("Correo");
        }
    }
}