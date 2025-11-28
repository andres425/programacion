package com.ejemplo.view;

import java.util.List;
import java.util.Map;

import com.ejemplo.modelo.Equipo;
import com.ejemplo.modelo.Jugador;
import com.ejemplo.modelo.Posicion;
import com.ejemplo.modelo.PosicionTabla;
import com.ejemplo.modelo.Torneo;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class VistaEquipos extends VistaBase {

    // 💡 Recomendación: Haz 'torneo' un campo de la clase para que sea accesible en otros métodos.
    // private final Torneo torneo; // (Descomentar si usas la tabla en otro método)

    public VistaEquipos(Torneo torneo) {
        super("⚽ Gestión de Equipos");

        // 🔹 Campos de entrada
        TextField txtNombreEquipo = new TextField();
        txtNombreEquipo.setPromptText("Nombre del equipo");

        Button btnAgregarEquipo = new Button("Agregar Equipo");

        TextField txtNombreJugador = new TextField();
        txtNombreJugador.setPromptText("Nombre del jugador");

        Spinner<Integer> spnEdad = new Spinner<>(12, 60, 18);
        Spinner<Integer> spnNumero = new Spinner<>(1, 99, 10);

        ComboBox<Posicion> cmbPosicion = new ComboBox<>();
        cmbPosicion.getItems().setAll(Posicion.values());

        ComboBox<Equipo> cmbEquipos = new ComboBox<>();
        // 💡 Mejor práctica: usar setAll en lugar de addAll para refrescar
        cmbEquipos.getItems().setAll(torneo.getEquipos());

        Button btnAgregarJugador = new Button("Agregar Jugador");
        // ❌ Eliminamos la definición del botón 'btnMostrarTabla' y su lógica
        Button btnMostrarTabla = new Button("Mostrar Tabla"); // Se mantiene la definición por el layout

        TextArea salida = new TextArea();
        salida.setEditable(false);
        salida.setPrefHeight(250);

        // 🔹 Acciones
        btnAgregarEquipo.setOnAction(e -> {
            try {
                String nombre = txtNombreEquipo.getText().trim();
                torneo.agregarEquipo(new Equipo(nombre));
                cmbEquipos.getItems().setAll(torneo.getEquipos());
                salida.setText("✅ Equipo agregado: " + nombre);
                txtNombreEquipo.clear();
            } catch (Exception ex) {
                mostrarError("Error al agregar equipo", ex.getMessage());
            }
        });

        btnAgregarJugador.setOnAction(e -> {
            try {
                Equipo equipo = cmbEquipos.getValue();
                if (equipo == null) {
                    mostrarError("Selecciona un equipo", "Debes elegir un equipo primero.");
                    return;
                }
                String nombre = txtNombreJugador.getText().trim();
                int edad = spnEdad.getValue();
                int numero = spnNumero.getValue();
                Posicion pos = cmbPosicion.getValue();

                if (nombre.isEmpty() || pos == null) {
                    mostrarError("Campos vacíos", "Debes llenar todos los campos del jugador.");
                    return;
                }

                // 🚨 CORRECCIÓN CLAVE: Pasamos el objeto 'equipo' al constructor de Jugador
                // Asume que el constructor es: Jugador(String nombre, int edad, Posicion pos, int numero, Equipo equipo)
                Jugador jugador = new Jugador(nombre, edad, pos, numero, equipo);
                
                torneo.agregarJugadorEquipo(equipo, jugador);
                salida.setText("✅ Jugador agregado: " + nombre + " al equipo " + equipo.getNombre());

                txtNombreJugador.clear();
            } catch (Exception ex) {
                mostrarError("Error al agregar jugador", ex.getMessage());
            }
        });

        // ❌ Eliminamos el manejador de eventos para btnMostrarTabla

        // 🔹 Layout
        VBox boxEquipo = new VBox(10, new Text("Agregar Equipo"), txtNombreEquipo, btnAgregarEquipo);
        VBox boxJugador = new VBox(10, new Text("Agregar Jugador"),
                new HBox(5, new Label("Equipo:"), cmbEquipos),
                txtNombreJugador,
                new HBox(10, new Label("Edad:"), spnEdad, new Label("Número:"), spnNumero),
                new HBox(10, new Label("Posición:"), cmbPosicion),
                btnAgregarJugador);

        VBox boxBotones = new VBox(15, boxEquipo, boxJugador, btnMostrarTabla, salida);
        boxBotones.setPadding(new Insets(20));
        boxBotones.setAlignment(Pos.TOP_CENTER);

        getChildren().add(boxBotones);
    }

    // 🛑 Dejamos solo el método auxiliar 'mostrarError'
    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}