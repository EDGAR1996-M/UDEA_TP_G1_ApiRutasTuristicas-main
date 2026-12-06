package rutasturisticas.api.dominio.entidades;

import java.util.List;

public enum IdiomaSoportado {
    ESPANOL("es", "Español", List.of("América del Sur"), "Ruta por ",
            "Recorrido turístico por {sitio} en {ciudad}, Colombia.",
            "Visita a {sitio}, un lugar destacado de {ciudad}, Colombia."),
    INGLES("en", "Inglés", List.of("América del Norte", "Oceanía", "Antártida"), "Tour of ",
            "A tour of {sitio} in {ciudad}, Colombia.",
            "Visit {sitio}, a highlight of {ciudad}, Colombia."),
    FRANCES("fr", "Francés", List.of("Europa", "África"), "Circuit à ",
            "Découverte de {sitio} à {ciudad}, en Colombie.",
            "Visite de {sitio}, un lieu remarquable de {ciudad}, en Colombie."),
    PORTUGUES("pt", "Portugués", List.of("América del Sur", "Europa"), "Passeio por ",
            "Passeio turístico por {sitio} em {ciudad}, Colômbia.",
            "Visita a {sitio}, um lugar especial de {ciudad}, Colômbia."),
    ARABE("ar", "Árabe", List.of("África", "Asia"), "جولة في ",
            "جولة سياحية في {sitio} بمدينة {ciudad} في كولومبيا.",
            "زيارة {sitio}، أحد أبرز معالم {ciudad} في كولومبيا."),
    CHINO("zh", "Chino mandarín", List.of("Asia"), "游览",
            "游览哥伦比亚{ciudad}的{sitio}。",
            "参观哥伦比亚{ciudad}的特色景点{sitio}。"),
    HINDI("hi", "Hindi", List.of("Asia"), "यात्रा: ",
            "कोलंबिया के {ciudad} में {sitio} की सैर।",
            "कोलंबिया के {ciudad} के प्रमुख स्थल {sitio} की यात्रा।"),
    SUIJILI("sw", "Suajili", List.of("África"), "Ziara ya ",
            "Ziara ya {sitio} katika {ciudad}, Kolombia.",
            "Tembelea {sitio}, kivutio maarufu cha {ciudad}, Kolombia.");

    private final String codigo;
    private final String nombre;
    private final List<String> continentes;
    private final String prefijoRuta;
    private final String descripcionRuta;
    private final String descripcionParada;

    IdiomaSoportado(
            String codigo,
            String nombre,
            List<String> continentes,
            String prefijoRuta,
            String descripcionRuta,
            String descripcionParada) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.continentes = continentes;
        this.prefijoRuta = prefijoRuta;
        this.descripcionRuta = descripcionRuta;
        this.descripcionParada = descripcionParada;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public List<String> getContinentes() {
        return continentes;
    }

    public String nombreRuta(String sitio) {
        return prefijoRuta + sitio;
    }

    public String descripcionRuta(String sitio, String ciudad) {
        return completar(descripcionRuta, sitio, ciudad);
    }

    public String descripcionParada(String sitio, String ciudad) {
        return completar(descripcionParada, sitio, ciudad);
    }

    private String completar(String plantilla, String sitio, String ciudad) {
        return plantilla.replace("{sitio}", sitio).replace("{ciudad}", ciudad);
    }
}
