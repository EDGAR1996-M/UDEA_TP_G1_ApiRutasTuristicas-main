package rutasturisticas.api.aplicacion.servicios;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import rutasturisticas.api.dominio.entidades.Ciudad;
import rutasturisticas.api.dominio.entidades.ContenidoTraducido;
import rutasturisticas.api.dominio.entidades.IdiomaSoportado;
import rutasturisticas.api.dominio.entidades.Pais;
import rutasturisticas.api.dominio.entidades.Parada;
import rutasturisticas.api.dominio.entidades.Ruta;
import rutasturisticas.api.dominio.entidades.Tipo;
import rutasturisticas.api.infraestructura.repositorios.ICiudadRepositorio;
import rutasturisticas.api.infraestructura.repositorios.IPaisRepositorio;
import rutasturisticas.api.infraestructura.repositorios.IParadaRepositorio;
import rutasturisticas.api.infraestructura.repositorios.IRutaRepositorio;
import rutasturisticas.api.infraestructura.repositorios.ITipoRepositorio;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ColombiaCatalogoInicial implements ApplicationRunner {

    private static final List<SitioTuristico> SITIOS = List.of(
            new SitioTuristico("Andina", "Bogotá", -74.0721, 4.7110, "Monserrate",
                    -74.0559, 4.6055, "Caminata"),
            new SitioTuristico("Andina", "Medellín", -75.5636, 6.2442, "Comuna 13",
                    -75.6143, 6.2518, "Caminata"),
            new SitioTuristico("Andina", "Salento", -75.5705, 4.6370, "Valle de Cocora",
                    -75.4872, 4.6370, "Caminata"),
            new SitioTuristico("Andina", "Villa de Leyva", -73.5247, 5.6330, "Plaza Mayor",
                    -73.5247, 5.6332, "Caminata"),

            new SitioTuristico("Caribe", "Cartagena", -75.4794, 10.3910, "Centro Histórico",
                    -75.5496, 10.4236, "Caminata"),
            new SitioTuristico("Caribe", "Santa Marta", -74.1990, 11.2408, "Parque Tayrona",
                    -73.9360, 11.3170, "Caminata"),
            new SitioTuristico("Caribe", "Riohacha", -72.9072, 11.5444, "Cabo de la Vela",
                    -72.0030, 12.2130, "Bus Turístico"),
            new SitioTuristico("Caribe", "Valledupar", -73.2532, 10.4631, "Balneario Hurtado",
                    -73.2660, 10.4860, "Caminata"),

            new SitioTuristico("Pacífica", "Nuquí", -77.2667, 5.7125, "Parque Utría",
                    -77.3150, 6.0140, "Fluvial"),
            new SitioTuristico("Pacífica", "Buenaventura", -77.0312, 3.8801, "Bahía Málaga",
                    -77.3560, 4.0500, "Fluvial"),
            new SitioTuristico("Pacífica", "Guapi", -77.8850, 2.5690, "Isla Gorgona",
                    -78.1660, 2.9700, "Fluvial"),
            new SitioTuristico("Pacífica", "Cali", -76.5320, 3.4516, "Barrio San Antonio",
                    -76.5440, 3.4460, "Caminata"),

            new SitioTuristico("Orinoquía", "Villavicencio", -73.6266, 4.1420, "Bioparque Los Ocarros",
                    -73.6330, 4.1760, "Bus Turístico"),
            new SitioTuristico("Orinoquía", "La Macarena", -73.7840, 2.1830, "Caño Cristales",
                    -73.7800, 2.2600, "Caminata"),
            new SitioTuristico("Orinoquía", "Puerto Carreño", -67.4859, 6.1890, "Río Bita",
                    -67.4800, 6.1000, "Fluvial"),
            new SitioTuristico("Orinoquía", "Yopal", -72.3959, 5.3378, "Parque La Iguana",
                    -72.3960, 5.3460, "Caminata"),

            new SitioTuristico("Amazonía", "Leticia", -69.9400, -4.2150, "Parque Santander",
                    -69.9400, -4.2150, "Caminata"),
            new SitioTuristico("Amazonía", "Puerto Nariño", -70.3600, -3.7800, "Lagos de Tarapoto",
                    -70.4300, -3.7700, "Fluvial"),
            new SitioTuristico("Amazonía", "Mocoa", -76.6470, 1.1500, "Cascada Fin del Mundo",
                    -76.6500, 1.1250, "Caminata"),
            new SitioTuristico("Amazonía", "San José del Guaviare", -72.6400, 2.5700, "Puerta de Orión",
                    -72.6000, 2.5500, "Caminata"),

            new SitioTuristico("Insular", "San Andrés", -81.7000, 12.5800, "Johnny Cay",
                    -81.6900, 12.5830, "Fluvial"),
            new SitioTuristico("Insular", "San Andrés", -81.7000, 12.5800, "West View",
                    -81.7300, 12.5300, "Bus Turístico"),
            new SitioTuristico("Insular", "San Andrés", -81.7000, 12.5800, "Manglar Old Point",
                    -81.6800, 12.5500, "Caminata"),
            new SitioTuristico("Insular", "Providencia", -81.3700, 13.3500, "Cayo Cangrejo",
                    -81.3600, 13.3500, "Fluvial"));

    private final IPaisRepositorio paisRepositorio;
    private final ICiudadRepositorio ciudadRepositorio;
    private final ITipoRepositorio tipoRepositorio;
    private final IRutaRepositorio rutaRepositorio;
    private final IParadaRepositorio paradaRepositorio;

    public ColombiaCatalogoInicial(
            IPaisRepositorio paisRepositorio,
            ICiudadRepositorio ciudadRepositorio,
            ITipoRepositorio tipoRepositorio,
            IRutaRepositorio rutaRepositorio,
            IParadaRepositorio paradaRepositorio) {
        this.paisRepositorio = paisRepositorio;
        this.ciudadRepositorio = ciudadRepositorio;
        this.tipoRepositorio = tipoRepositorio;
        this.rutaRepositorio = rutaRepositorio;
        this.paradaRepositorio = paradaRepositorio;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Pais colombia = obtenerColombia();
        Map<String, Tipo> tipos = obtenerTipos();
        Map<String, Ciudad> ciudades = obtenerCiudades(colombia);
        Map<String, Ruta> rutas = obtenerRutas();
        Map<String, Parada> paradas = obtenerParadas();

        for (SitioTuristico sitio : SITIOS) {
            Ciudad ciudad = ciudades.computeIfAbsent(sitio.ciudad(), nombre ->
                    ciudadRepositorio.save(new Ciudad(
                            0,
                            nombre,
                            colombia,
                            BigDecimal.valueOf(sitio.ciudadLongitud()),
                            BigDecimal.valueOf(sitio.ciudadLatitud()))));
            Tipo tipo = tipos.computeIfAbsent(sitio.tipo(), this::crearTipo);
            String nombreRuta = IdiomaSoportado.ESPANOL.nombreRuta(sitio.nombre());
            String claveRuta = claveRuta(ciudad.getId(), nombreRuta);

            Ruta ruta = rutas.computeIfAbsent(claveRuta, clave -> new Ruta());
            ruta.setNombre(nombreRuta);
            ruta.setCiudad(ciudad);
            ruta.setTipo(tipo);
            ruta.setRegion(sitio.region());
            ruta.setDescripcion(IdiomaSoportado.ESPANOL.descripcionRuta(sitio.nombre(), sitio.ciudad()));
            ruta.getIdiomasDisponibles().clear();
            ruta.getTraducciones().clear();
            for (IdiomaSoportado idioma : IdiomaSoportado.values()) {
                ruta.getIdiomasDisponibles().add(idioma.getCodigo());
                ruta.getTraducciones().put(idioma.getCodigo(), new ContenidoTraducido(
                        idioma.nombreRuta(sitio.nombre()),
                        idioma.descripcionRuta(sitio.nombre(), sitio.ciudad())));
            }
            ruta = rutaRepositorio.save(ruta);
            rutas.put(claveRuta, ruta);

            String claveParada = claveParada(ruta.getId(), sitio.nombre());
            Parada parada = paradas.computeIfAbsent(claveParada, clave -> new Parada());
            parada.setOrden(1);
            parada.setNombre(sitio.nombre());
            parada.setRuta(ruta);
            parada.setLongitud(BigDecimal.valueOf(sitio.longitud()));
            parada.setLatitud(BigDecimal.valueOf(sitio.latitud()));
            parada.setTiempo(60);
            parada.setDescripcion(IdiomaSoportado.ESPANOL.descripcionParada(sitio.nombre(), sitio.ciudad()));
            parada.getIdiomasDisponibles().clear();
            parada.getTraducciones().clear();
            for (IdiomaSoportado idioma : IdiomaSoportado.values()) {
                parada.getIdiomasDisponibles().add(idioma.getCodigo());
                parada.getTraducciones().put(idioma.getCodigo(), new ContenidoTraducido(
                        sitio.nombre(),
                        idioma.descripcionParada(sitio.nombre(), sitio.ciudad())));
            }
            paradaRepositorio.save(parada);
            paradas.put(claveParada, parada);
        }
    }

    static List<SitioTuristico> sitiosIniciales() {
        return SITIOS;
    }

    private Pais obtenerColombia() {
        return paisRepositorio.findAll().stream()
                .filter(pais -> "CO".equalsIgnoreCase(pais.getCodigoalfa2()))
                .findFirst()
                .orElseGet(() -> paisRepositorio.save(new Pais(0, "Colombia", "CO")));
    }

    private Map<String, Tipo> obtenerTipos() {
        Map<String, Tipo> tipos = new HashMap<>();
        tipoRepositorio.findAll().forEach(tipo -> tipos.put(tipo.getNombre().toLowerCase(), tipo));
        return tipos;
    }

    private Tipo crearTipo(String nombre) {
        return tipoRepositorio.findAll().stream()
                .filter(tipo -> tipo.getNombre().equalsIgnoreCase(nombre))
                .findFirst()
                .orElseGet(() -> tipoRepositorio.save(new Tipo(0, nombre)));
    }

    private Map<String, Ciudad> obtenerCiudades(Pais colombia) {
        Map<String, Ciudad> ciudades = new HashMap<>();
        ciudadRepositorio.findAll().stream()
                .filter(ciudad -> ciudad.getPais() != null && ciudad.getPais().getId() == colombia.getId())
                .forEach(ciudad -> ciudades.put(ciudad.getNombre(), ciudad));
        return ciudades;
    }

    private Map<String, Ruta> obtenerRutas() {
        Map<String, Ruta> rutas = new HashMap<>();
        rutaRepositorio.findAll().forEach(ruta ->
                rutas.put(claveRuta(ruta.getCiudad().getId(), ruta.getNombre()), ruta));
        return rutas;
    }

    private Map<String, Parada> obtenerParadas() {
        Map<String, Parada> paradas = new HashMap<>();
        paradaRepositorio.findAll().forEach(parada ->
                paradas.put(claveParada(parada.getRuta().getId(), parada.getNombre()), parada));
        return paradas;
    }

    private String claveRuta(int idCiudad, String nombre) {
        return idCiudad + ":" + nombre;
    }

    private String claveParada(int idRuta, String nombre) {
        return idRuta + ":" + nombre;
    }

    record SitioTuristico(
            String region,
            String ciudad,
            double ciudadLongitud,
            double ciudadLatitud,
            String nombre,
            double longitud,
            double latitud,
            String tipo) {
    }
}
