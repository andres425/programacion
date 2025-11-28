package com.ejemplo.modelo;

import java.util.*;
import javax.swing.JOptionPane;

public class Torneo {

    private String nombre;
    private final List<Equipo> equipos = new ArrayList<>();
    private final List<Partido> partidos = new ArrayList<>();
    private Map<String, List<Equipo>> grupos = new LinkedHashMap<>();

    // ❌ ELIMINADO: private String nombreGrupo; (Incorrecto aquí)

    private boolean sorteoRealizado = false;
    private boolean partidosGenerados = false;
    private boolean gruposGenerados = false;

    public Torneo(String nombre) {
        setNombre(nombre);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty() ||
                !nombre.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")) {
            throw new IllegalArgumentException(
                    "El nombre del torneo debe contener solo letras y no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public List<Equipo> getEquipos() {
        return equipos;
    }

    public List<Partido> getPartidos() {
        return partidos;
    }

    public Map<String, List<Equipo>> getGrupos() {
        return grupos;
    }

    public void setGrupos(Map<String, List<Equipo>> grupos) {
        this.grupos = grupos;
    }

    // ❌ ELIMINADOS: getNombreGrupo() y setNombreGrupo() (Pertenecen a la clase Equipo)

    public boolean puedeIniciar() {
        return equipos.size() >= 8;
    }

    // ---------------- EQUIPOS ----------------
    public void agregarEquipo(Equipo equipo) {
        if (equipos.stream().anyMatch(e -> e.getNombre().equalsIgnoreCase(equipo.getNombre()))) {
            throw new IllegalArgumentException("Ya existe un equipo con ese nombre");
        }
        equipos.add(equipo);
    }

    public void agregarEquipo(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del equipo no puede estar vacío");
        }
        agregarEquipo(new Equipo(nombre));
    }

    public void agregarJugadorEquipo(Equipo equipo, Jugador jugador) {
        if (equipo != null) {
            equipo.agregarJugador(jugador);
        } else {
            throw new IllegalArgumentException("El equipo no puede ser nulo");
        }
    }

    // ---------------- GRUPOS ----------------
    public void crearGrupos() {
        if (sorteoRealizado) {
            throw new IllegalStateException("⚠️ El sorteo ya fue realizado. No se puede repetir.");
        }

        if (equipos.size() < 12) {
            throw new IllegalStateException("Se necesitan mínimo 12 equipos para crear grupos.");
        }

        // 1. Limpiar estructuras para un nuevo sorteo
        grupos.clear();
        partidos.clear();

        // 2. Copiar y mezclar los equipos para el sorteo aleatorio
        List<Equipo> copia = new ArrayList<>(equipos);
        Collections.shuffle(copia);

        int totalEquipos = copia.size();
        
        // 3. Lógica para determinar el tamaño de los grupos
        int equiposPorGrupo = (totalEquipos % 4 == 0) ? 4 : (totalEquipos % 3 == 0 ? 3 : 4); 
        int cantidadGrupos = (equiposPorGrupo > 0) ? totalEquipos / equiposPorGrupo : 0;
        
        // 4. Asignar equipos a grupos
        for (int i = 0; i < cantidadGrupos; i++) {
            String nombreGrupo = "Grupo " + (char) ('A' + i);
            List<Equipo> equiposGrupo = new ArrayList<>();
            
            for (int j = 0; j < equiposPorGrupo && !copia.isEmpty(); j++) {
                Equipo equipoAsignado = copia.remove(0);
                
                // ⭐ ESTO FUNCIONARÁ SI setNombreGrupo() ESTÁ EN LA CLASE EQUIPO
                // En el código original de la pregunta anterior, estabas llamando a este método
                // en un objeto Equipo (equipoAsignado), que es lo correcto.
                equipoAsignado.setNombreGrupo(nombreGrupo); 
                
                equiposGrupo.add(equipoAsignado);
            }
            
            grupos.put(nombreGrupo, equiposGrupo);
            
            // 5. Generar partidos internos del grupo
            generarPartidosDelGrupo(equiposGrupo);
        }
        
        // 6. Manejo de equipos restantes
        if (!copia.isEmpty()) {
            System.out.println("⚠️ Quedaron equipos sin asignar: " + copia.size());
        }

        gruposGenerados = true;
        partidosGenerados = true;
        sorteoRealizado = true; // ✅ marcar que el sorteo fue hecho
    }

    // ---------------- PARTIDOS ----------------
    private void generarPartidosDelGrupo(List<Equipo> equiposGrupo) {
        for (int i = 0; i < equiposGrupo.size(); i++) {
            for (int j = i + 1; j < equiposGrupo.size(); j++) {
                Equipo local = equiposGrupo.get(i);
                Equipo visitante = equiposGrupo.get(j);

                // 👇 esto es clave: se agrega a la lista general de partidos del torneo
                partidos.add(new Partido(local, visitante));
            }
        }
    }

    public void programarPartido(Partido partido, String fechaTexto) {
        if (partido == null)
            throw new IllegalArgumentException("El partido no puede ser nulo");
        partido.setFecha(fechaTexto);
    }

    public void agregarPartido(Partido partido) {
        if (partido == null) {
            throw new IllegalArgumentException("El partido no puede ser nulo");
        }
        this.partidos.add(partido);
    }

    public void registrarResultado(Partido partido, int golesLocal, int golesVisitante) {
        if (partido == null)
            throw new IllegalArgumentException("El partido no puede ser nulo");
        partido.registrarResultados(golesLocal, golesVisitante);
    }

    // ---------------- TABLAS ----------------
   

    public boolean todosPartidosDeGruposJugados() {
        if (partidos.isEmpty())
            return false;
        return partidos.stream().allMatch(Partido::getJugado);
    }

    public List<Equipo> obtenerClasificados() {
        List<Equipo> clasificados = new ArrayList<>();
        if (grupos.isEmpty()) {
            JOptionPane.showMessageDialog(null, "⚠ No hay grupos generados.");
            return clasificados;
        }

        List<Equipo> primeros = new ArrayList<>();
        List<Equipo> segundos = new ArrayList<>();
        List<Equipo> terceros = new ArrayList<>();

        for (List<Equipo> grupo : grupos.values()) {
            grupo.sort((e1, e2) -> {
                int cmp = Integer.compare(e2.getPuntos(), e1.getPuntos());
                if (cmp == 0)
                    cmp = Integer.compare((e2.getGolesFavor() - e2.getGolesContra()),
                                    (e1.getGolesFavor() - e1.getGolesContra()));
                if (cmp == 0)
                    cmp = Integer.compare(e2.getGolesFavor(), e1.getGolesFavor());
                return cmp;
            });

            if (grupo.size() > 0)
                primeros.add(grupo.get(0));
            if (grupo.size() > 1)
                segundos.add(grupo.get(1));
            if (grupo.size() > 2)
                terceros.add(grupo.get(2));
        }

        clasificados.addAll(primeros);
        clasificados.addAll(segundos);

        if (clasificados.size() < 8 && !terceros.isEmpty()) {
            terceros.sort((e1, e2) -> {
                int cmp = Integer.compare(e2.getPuntos(), e1.getPuntos());
                if (cmp == 0)
                    cmp = Integer.compare((e2.getGolesFavor() - e2.getGolesContra()),
                                    (e1.getGolesFavor() - e1.getGolesContra()));
                if (cmp == 0)
                    cmp = Integer.compare(e2.getGolesFavor(), e1.getGolesFavor());
                return cmp;
            });

            for (int i = 0; i < terceros.size() && clasificados.size() < 8; i++) {
                clasificados.add(terceros.get(i));
            }
        }

        return clasificados;
    }

    public List<Equipo> clasificarOchoMejores() {
        return obtenerClasificados();
    }

    public String mostrarPartidos() {
        if (partidos.isEmpty()) {
            return "⚠️ No hay partidos generados aún.";
        }

        StringBuilder sb = new StringBuilder("📅 PARTIDOS GENERADOS:\n\n");
        for (Partido p : partidos) {
            sb.append("⚽ ")
              .append(p.getEquipoLocal().getNombre())
              .append(" vs ")
              .append(p.getEquipoVisitante().getNombre());
            if (p.getFechaHora() != null) {
                sb.append(" - Fecha: ").append(p.getFechaHora());
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    public String mostrarGrupos() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, List<Equipo>> entry : grupos.entrySet()) {
            sb.append(entry.getKey()).append(":\n");
            for (Equipo e : entry.getValue()) {
                sb.append("   - ").append(e.getNombre()).append("\n");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private Equipo buscarEquipoPorNombre(String nombre) {
        for (Equipo e : equipos) {
            if (e.getNombre().equalsIgnoreCase(nombre)) {
                return e;
            }
        }
        return null;
    }

    public List<Jugador> mostrarGoleadores() {
        List<Jugador> goleadores = new ArrayList<>();
        
        // Reunir todos los jugadores de todos los equipos
        for (Equipo e : equipos) {
            goleadores.addAll(e.getJugadores());
        }

        // Ordenar por cantidad de goles (mayor a menor)
        goleadores.sort((a, b) -> Integer.compare(b.getGoles(), a.getGoles()));

        return goleadores;
    }

    public void generarPartidosDeGrupos() {
        for (List<Equipo> grupo : grupos.values()) {
            generarPartidosDelGrupo(grupo);
        }
    }

    public boolean isSorteoRealizado() {
        return sorteoRealizado;
    }

    public void setSorteoRealizado(boolean sorteoRealizado) {
        this.sorteoRealizado = sorteoRealizado;
    }

   public Map<String, List<Equipo>> obtenerTablaGeneralPorGrupo() {
    Map<String, List<Equipo>> tablaOrdenadaPorGrupo = new LinkedHashMap<>();

    // 1. Iterar sobre cada grupo del torneo
    for (Map.Entry<String, List<Equipo>> entry : grupos.entrySet()) {
        // Creamos una copia del grupo para ordenarlo sin afectar la lista original
        List<Equipo> grupo = new ArrayList<>(entry.getValue()); 

        // 2. Lógica de ordenamiento: Puntos > Diferencia de Gol > Goles a Favor
        grupo.sort((e1, e2) -> {
            int cmp = Integer.compare(e2.getPuntos(), e1.getPuntos());
            if (cmp == 0)
                cmp = Integer.compare((e2.getGolesFavor() - e2.getGolesContra()),
                                      (e1.getGolesFavor() - e1.getGolesContra()));
            if (cmp == 0)
                cmp = Integer.compare(e2.getGolesFavor(), e1.getGolesFavor());
            return cmp;
        });

        tablaOrdenadaPorGrupo.put(entry.getKey(), grupo);
    }
    return tablaOrdenadaPorGrupo;
}
}