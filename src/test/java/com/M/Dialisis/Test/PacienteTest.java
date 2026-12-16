package com.M.Dialisis.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.M.Dialisis.model.Historial;
import com.M.Dialisis.model.Paciente;
import com.M.Dialisis.model.PersonalSanitario;

public class PacienteTest {

    @Test
    @DisplayName("Constructor vacío crea un paciente con valores por defecto")
    public void constructorVacio_SinParametros_ValoresPorDefecto() {
        //arrange
        Paciente paciente;

        //act
        paciente = new Paciente();

        //assert
        assertNull(paciente.getDni());
        assertEquals(0.0f, paciente.getPesoSeco());
        assertEquals(0.0f, paciente.getPeso());
        assertEquals(0.0f, paciente.getAltura());
        assertEquals(0, paciente.getEdad());
        assertNull(paciente.getSexo());
        assertNull(paciente.getRutinaActual());
        assertFalse(paciente.isDialisisEnCurso());
        assertNull(paciente.getHistoriales());
        assertNull(paciente.getPersonalSanitario());
    }

    @Test
    @DisplayName("Constructor con parámetros inicializa correctamente todos los datos clínicos")
    public void constructorParametros_DatosValidos_AsignaAtributos() {
        //arrange
        String dni = "12345678A";
        float pesoSeco = 68.5f;
        float peso = 70.2f;
        float altura = 1.75f;
        int edad = 54;
        String sexo = "M";
        String rutina = "RAPIDO";
        boolean dialisisEnCurso = true;

        //act
        Paciente paciente = new Paciente(
                dni, pesoSeco, peso, altura, edad, sexo, rutina, dialisisEnCurso);

        //assert
        assertEquals("12345678A", paciente.getDni());
        assertEquals(68.5f, paciente.getPesoSeco());
        assertEquals(70.2f, paciente.getPeso());
        assertEquals(1.75f, paciente.getAltura());
        assertEquals(54, paciente.getEdad());
        assertEquals("M", paciente.getSexo());
        assertEquals("RAPIDO", paciente.getRutinaActual());
        assertTrue(paciente.isDialisisEnCurso());
    }

    @Test
    @DisplayName("Setters y Getters modifican y devuelven atributos y relaciones correctamente")
    public void settersYGetters_NuevosValores_ActualizaCorrectamente() {
        //arrange
        Paciente paciente = new Paciente();
        List<Historial> historiales = new ArrayList<>();
        historiales.add(new Historial());
        PersonalSanitario personal = new PersonalSanitario();
        personal.setId("MED-01");

        //act
        paciente.setDni("87654321B");
        paciente.setPesoSeco(60.0f);
        paciente.setPeso(61.5f);
        paciente.setAltura(1.65f);
        paciente.setEdad(42);
        paciente.setSexo("F");
        paciente.setRutinaActual("LENTO");
        paciente.setDialisisEnCurso(false);
        paciente.setHistoriales(historiales);
        paciente.setPersonalSanitario(personal);

        //assert
        assertEquals("87654321B", paciente.getDni());
        assertEquals(60.0f, paciente.getPesoSeco());
        assertEquals(61.5f, paciente.getPeso());
        assertEquals(1.65f, paciente.getAltura());
        assertEquals(42, paciente.getEdad());
        assertEquals("F", paciente.getSexo());
        assertEquals("LENTO", paciente.getRutinaActual());
        assertFalse(paciente.isDialisisEnCurso());
        assertEquals(1, paciente.getHistoriales().size());
        assertEquals("MED-01", paciente.getPersonalSanitario().getId());
    }
}