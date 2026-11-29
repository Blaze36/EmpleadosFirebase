package com.example.empleados;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Patterns;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class EmpleadoFormActivity extends AppCompatActivity {

    public static final String EXTRA_EMPLEADO = "empleado";

    private EmpleadoRepository repositorio;
    private Empleado original;
    private boolean conectado;

    private TextInputLayout tilNombre;
    private TextInputLayout tilApellido;
    private TextInputLayout tilPuesto;
    private TextInputLayout tilDepartamento;
    private TextInputLayout tilCorreo;
    private TextInputLayout tilTelefono;
    private TextInputLayout tilSalario;
    private TextInputLayout tilFecha;
    private TextInputEditText etNombre;
    private TextInputEditText etApellido;
    private TextInputEditText etPuesto;
    private TextInputEditText etDepartamento;
    private TextInputEditText etCorreo;
    private TextInputEditText etTelefono;
    private TextInputEditText etSalario;
    private TextInputEditText etFecha;
    private MaterialButton btnGuardar;
    private MaterialButton btnEliminar;
    private LinearProgressIndicator progreso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_empleado_form);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        tilNombre = findViewById(R.id.tilNombre);
        tilApellido = findViewById(R.id.tilApellido);
        tilPuesto = findViewById(R.id.tilPuesto);
        tilDepartamento = findViewById(R.id.tilDepartamento);
        tilCorreo = findViewById(R.id.tilCorreo);
        tilTelefono = findViewById(R.id.tilTelefono);
        tilSalario = findViewById(R.id.tilSalario);
        tilFecha = findViewById(R.id.tilFecha);
        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etPuesto = findViewById(R.id.etPuesto);
        etDepartamento = findViewById(R.id.etDepartamento);
        etCorreo = findViewById(R.id.etCorreo);
        etTelefono = findViewById(R.id.etTelefono);
        etSalario = findViewById(R.id.etSalario);
        etFecha = findViewById(R.id.etFecha);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnEliminar = findViewById(R.id.btnEliminar);
        progreso = findViewById(R.id.progreso);

        original = (Empleado) getIntent().getSerializableExtra(EXTRA_EMPLEADO);
        if (original != null) {
            getSupportActionBar().setTitle(R.string.titulo_editar);
            rellenarFormulario(original);
            btnEliminar.setVisibility(View.VISIBLE);
        } else {
            getSupportActionBar().setTitle(R.string.titulo_nuevo);
        }

        etFecha.setOnClickListener(v -> mostrarSelectorFecha());
        btnGuardar.setOnClickListener(v -> guardar());
        btnEliminar.setOnClickListener(v -> confirmarEliminacion());

        repositorio = new EmpleadoRepository(this);
        repositorio.escucharConexion(estado -> conectado = estado);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        repositorio.detenerEscucha();
        super.onDestroy();
    }

    private void guardar() {
        if (!validarFormulario()) {
            mostrar(getString(R.string.error_revisar));
            return;
        }
        if (!conectado) {
            mostrar(getString(R.string.aviso_sin_conexion));
        }
        mostrarCargando(true);
        Empleado empleado = leerFormulario();
        if (original == null) {
            repositorio.crear(empleado, alTerminar(R.string.guardado_ok, R.string.error_guardar));
        } else {
            repositorio.actualizar(empleado, alTerminar(R.string.guardado_ok, R.string.error_guardar));
        }
    }

    private void confirmarEliminacion() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.titulo_eliminar)
                .setMessage(getString(R.string.mensaje_eliminar, original.nombreCompleto()))
                .setPositiveButton(R.string.eliminar, (dialogo, opcion) -> {
                    mostrarCargando(true);
                    repositorio.eliminar(original.getId(),
                            alTerminar(R.string.eliminado_ok, R.string.error_eliminar));
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    private EmpleadoRepository.OnOperacionListener alTerminar(int mensajeExito, int mensajeError) {
        return new EmpleadoRepository.OnOperacionListener() {
            @Override
            public void onExito() {
                Toast.makeText(EmpleadoFormActivity.this, mensajeExito, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String mensaje) {
                mostrarCargando(false);
                mostrar(getString(mensajeError, mensaje));
            }
        };
    }

    private boolean validarFormulario() {
        boolean valido = true;
        valido &= marcar(tilNombre, errorObligatorio(texto(etNombre)));
        valido &= marcar(tilApellido, errorObligatorio(texto(etApellido)));
        valido &= marcar(tilPuesto, errorObligatorio(texto(etPuesto)));
        valido &= marcar(tilDepartamento, errorObligatorio(texto(etDepartamento)));
        valido &= marcar(tilCorreo, errorCorreo(texto(etCorreo)));
        valido &= marcar(tilTelefono, errorTelefono(texto(etTelefono)));
        valido &= marcar(tilSalario, errorSalario(texto(etSalario)));
        valido &= marcar(tilFecha, errorObligatorio(texto(etFecha)));
        return valido;
    }

    private boolean marcar(TextInputLayout campo, String error) {
        campo.setError(error);
        return error == null;
    }

    private String errorObligatorio(String valor) {
        return valor.isEmpty() ? getString(R.string.error_obligatorio) : null;
    }

    private String errorCorreo(String valor) {
        if (valor.isEmpty()) {
            return getString(R.string.error_obligatorio);
        }
        return Patterns.EMAIL_ADDRESS.matcher(valor).matches() ? null : getString(R.string.error_correo);
    }

    private String errorTelefono(String valor) {
        if (valor.isEmpty()) {
            return getString(R.string.error_obligatorio);
        }
        return valor.matches("\\+?\\d{8,15}") ? null : getString(R.string.error_telefono);
    }

    private String errorSalario(String valor) {
        if (valor.isEmpty()) {
            return getString(R.string.error_obligatorio);
        }
        try {
            return Double.parseDouble(valor) > 0 ? null : getString(R.string.error_salario);
        } catch (NumberFormatException e) {
            return getString(R.string.error_salario);
        }
    }

    private Empleado leerFormulario() {
        Empleado empleado = new Empleado(
                texto(etNombre),
                texto(etApellido),
                texto(etPuesto),
                texto(etDepartamento),
                texto(etCorreo),
                texto(etTelefono),
                Double.parseDouble(texto(etSalario)),
                texto(etFecha));
        if (original != null) {
            empleado.setId(original.getId());
        }
        return empleado;
    }

    private void rellenarFormulario(Empleado empleado) {
        etNombre.setText(empleado.getNombre());
        etApellido.setText(empleado.getApellido());
        etPuesto.setText(empleado.getPuesto());
        etDepartamento.setText(empleado.getDepartamento());
        etCorreo.setText(empleado.getCorreo());
        etTelefono.setText(empleado.getTelefono());
        etSalario.setText(formatearSalario(empleado.getSalario()));
        etFecha.setText(empleado.getFechaIngreso());
    }

    private String formatearSalario(double salario) {
        return salario == Math.rint(salario) ? String.valueOf((long) salario) : String.valueOf(salario);
    }

    private void mostrarSelectorFecha() {
        Calendar calendario = Calendar.getInstance();
        try {
            Date fecha = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(texto(etFecha));
            if (fecha != null) {
                calendario.setTime(fecha);
            }
        } catch (ParseException e) {
            // Sin fecha válida previa: el selector muestra la fecha de hoy.
        }
        DatePickerDialog selector = new DatePickerDialog(this, (vista, anio, mes, dia) -> {
            etFecha.setText(String.format(Locale.US, "%04d-%02d-%02d", anio, mes + 1, dia));
            tilFecha.setError(null);
        }, calendario.get(Calendar.YEAR), calendario.get(Calendar.MONTH), calendario.get(Calendar.DAY_OF_MONTH));
        selector.getDatePicker().setMaxDate(System.currentTimeMillis());
        selector.show();
    }

    private void mostrarCargando(boolean cargando) {
        progreso.setVisibility(cargando ? View.VISIBLE : View.GONE);
        btnGuardar.setEnabled(!cargando);
        btnEliminar.setEnabled(!cargando);
    }

    private void mostrar(String mensaje) {
        Snackbar.make(findViewById(R.id.main), mensaje, Snackbar.LENGTH_LONG).show();
    }

    private String texto(TextInputEditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString().trim();
    }
}
