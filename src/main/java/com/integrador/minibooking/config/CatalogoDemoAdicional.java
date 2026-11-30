package com.integrador.minibooking.config;

import com.integrador.minibooking.model.*;

import java.util.HashSet;
import java.util.Set;

final class CatalogoDemoAdicional {
    private static final String ICONOS = "https://cdn-icons-png.flaticon.com/512/";

    private CatalogoDemoAdicional() {
    }

    static void cargar(ProductoDataLoader catalogo, Usuario admin1, Usuario admin2, Usuario admin3) {
        Categoria departamento = catalogo.obtenerCategoria(new Categoria(
                "Departamento", "Alojamientos modernos ubicados en zonas céntricas.", foto(6436826)));
        Categoria cabana = catalogo.obtenerCategoria(new Categoria(
                "Cabaña", "Cabañas cálidas en entornos naturales, ideales para descansar entre bosques y montañas.", foto(9246902)));
        Categoria villa = catalogo.obtenerCategoria(new Categoria("Villa", "Villa turistica", foto(28128900)));
        Categoria casa = catalogo.obtenerCategoria(new Categoria(
                "Casa", "Casas espaciosas ideales para familias o grupos.", foto(8266716)));
        Categoria chalet = catalogo.obtenerCategoria(new Categoria(
                "Chalet", "Alojamientos de montaña con espacios amplios para reunirse en familia.", foto(20584825)));

        Ciudad buenosAires = catalogo.obtenerCiudad(new Ciudad("Buenos Aires", "Argentina", "Buenos Aires"));
        Ciudad bariloche = catalogo.obtenerCiudad(new Ciudad("Bariloche", "Argentina", "Río Negro"));
        Ciudad angostura = catalogo.obtenerCiudad(new Ciudad("Villa La Angostura", "Argentina", "Neuquén"));
        Ciudad mendoza = catalogo.obtenerCiudad(new Ciudad("Mendoza", "Argentina", "Mendoza"));
        Ciudad pinamar = catalogo.obtenerCiudad(new Ciudad("Pinamar", "Argentina", "Buenos Aires"));

        catalogo.guardarSiFalta(alojamiento(
                "Penthouse Puerto Madero", 29953440, "4.9",
                "Salón panorámico, cocina con isla y ventanales sobre los diques.",
                "El living y el comedor comparten una planta abierta con ventanales de piso a techo.",
                "La cocina equipada y el dormitorio independiente permiten planear una estadía larga en la ciudad.",
                departamento, buenosAires,
                new Ubicacion("En la zona de los diques de Puerto Madero, cerca del paseo costero.", -34.6136, -58.3615,
                        "Av. Alicia Moreau de Justo, sector Dique 2"),
                Set.of(wifi(), cocina(), aire(), estacionamiento(), tv()),
                Set.of(imagen("Ventanales urbanos", 19699979), imagen("Cocina con isla", 7031209),
                        imagen("Dormitorio", 34996523), imagen("Interior del departamento", 6993193)),
                new Politica("Convivencia", "Sin eventos", "No se permiten fiestas ni reuniones con invitados externos.")
        ), admin1, false);

        catalogo.guardarSiFalta(alojamiento(
                "Departamento Palermo Soho", 6436826, "4.7",
                "Departamento luminoso con cocina integrada y un rincón para trabajar.",
                "El espacio principal une cocina y estar, con un sillón para descansar después de recorrer el barrio.",
                "La ubicación permite llegar a pie a cafés, ferias y comercios de Palermo Soho.",
                departamento, buenosAires,
                new Ubicacion("Palermo Soho, a pocas cuadras de Plaza Serrano.", -34.5895, -58.4305,
                        "Gurruchaga y Honduras"),
                Set.of(wifi(), cocina(), aire(), tv()),
                Set.of(imagen("Estar", 8418804), imagen("Cocina integrada", 6444968),
                        imagen("Dormitorio", 7524883), imagen("Ventanales del living", 12002390)),
                new Politica("Convivencia", "Horario de descanso", "Evitá ruidos entre las 22:00 y las 08:00.")
        ), admin1, false);

        catalogo.guardarSiFalta(alojamiento(
                "Chalet Patagonia", 20584825, "4.8",
                "Chalet de madera con hogar, cocina amplia y vistas de montaña.",
                "Construcción patagónica con espacios para compartir en familia y un living con hogar a leña.",
                "Una base para recorrer el Circuito Chico y volver a cocinar o descansar junto al fuego.",
                chalet, bariloche,
                new Ubicacion("Corredor del Circuito Chico, en un entorno de bosque.", -41.0848, -71.4828,
                        "Av. Exequiel Bustillo, sector Bahía Serena"),
                Set.of(wifi(), calefaccion(), cocina(), estacionamiento(), montana()),
                Set.of(imagen("Living con hogar", 18545165), imagen("Dormitorio de madera", 8040655),
                        imagen("Detalle de la chimenea", 9890649), imagen("Entorno de montaña", 953122)),
                new Politica("Seguridad", "Uso del hogar", "Usá únicamente la leña provista y apagá el fuego al salir.")
        ), admin2, false);

        catalogo.guardarSiFalta(alojamiento(
                "Cabaña Lago Escondido", 9246902, "4.9",
                "Cabaña de madera junto al lago, pensada para una escapada tranquila.",
                "Los interiores de madera y la luz natural acompañan una estadía pausada cerca de la costa.",
                "Cuenta con cocina, calefacción y un espacio exterior para disfrutar el entorno del bosque.",
                cabana, angostura,
                new Ubicacion("Zona de Bahía Manzano, cerca de la costa del Nahuel Huapi.", -40.7952, -71.5925,
                        "Los Pinos, sector Puerto Manzano"),
                Set.of(wifi(), cocina(), calefaccion(), estacionamiento(), montana()),
                Set.of(imagen("Exterior de madera", 6506309), imagen("Rincón de lectura", 40823988),
                        imagen("Interior luminoso", 38982999), imagen("Estar con madera y textiles", 30413721)),
                new Politica("Mascotas", "Mascotas con aviso", "Se admite una mascota pequeña con aviso previo.")
        ), admin2, false);

        catalogo.guardarSiFalta(alojamiento(
                "Villa Viñedos", 28128900, "4.8",
                "Villa con galería, piscina y espacios para compartir en una escapada mendocina.",
                "El estar se abre a la galería y al área de piscina, con espacio para almorzar al aire libre.",
                "La propiedad cuenta con cocina equipada y estacionamiento para quienes recorran la zona en auto.",
                villa, mendoza,
                new Ubicacion("Zona oeste de Mendoza, cerca del corredor del piedemonte.", -32.9049, -68.8843,
                        "Av. del Libertador, sector Parque General San Martín"),
                Set.of(wifi(), aire(), cocina(), estacionamiento(), piscina()),
                Set.of(imagen("Piscina al atardecer", 36676879), imagen("Galería exterior", 20702842),
                        imagen("Cocina y comedor", 30002784), imagen("Terraza de piscina", 40807982)),
                new Politica("Seguridad", "Uso de la piscina", "Los menores deben permanecer acompañados en el área de piscina.")
        ), admin3, false);

        catalogo.guardarSiFalta(alojamiento(
                "Casa frente al mar", 8266716, "4.8",
                "Casa costera con grandes ventanales y terraza para desayunar frente al mar.",
                "El living integrado mira hacia la costa. La galería resguarda del viento sin perder la vista.",
                "La cocina y la parrilla permiten preparar comidas después de un día de playa.",
                casa, pinamar,
                new Ubicacion("Franja costera de Pinamar, cerca de los accesos a la playa.", -37.1162, -56.8538,
                        "Av. del Mar y De las Artes"),
                Set.of(wifi(), cocina(), estacionamiento(), parrilla(), vistaAlMar()),
                Set.of(imagen("Living con vista al mar", 8266748), imagen("Galería costera", 8475520),
                        imagen("Balcón frente al agua", 14475872), imagen("Estar soleado", 19369803)),
                new Politica("Convivencia", "Uso de la terraza", "Respetá el horario de descanso y guardá el mobiliario si hay viento fuerte.")
        ), admin3, false);
    }

    private static Producto alojamiento(String titulo, int portada, String puntaje, String resumen,
                                       String descripcion, String segundaDescripcion, Categoria categoria,
                                       Ciudad ciudad, Ubicacion ubicacion, Set<Caracteristica> servicios,
                                       Set<Imagen> galeria, Politica norma) {
        return new Producto(titulo, foto(portada), puntaje,
                new HashSet<>(Set.of(new Descripcion(descripcion), new Descripcion(segundaDescripcion))),
                resumen, true, new HashSet<>(Set.of(
                        new Politica("Horarios", "Check-in", "Ingreso desde las 15:00."),
                        new Politica("Horarios", "Check-out", "Salida hasta las 11:00."),
                        new Politica("Normas", "No fumar", "No se permite fumar en el interior."),
                        norma
                )), categoria, ubicacion, new HashSet<>(servicios), new HashSet<>(galeria), ciudad);
    }

    private static String foto(int id) {
        return "https://images.pexels.com/photos/%d/pexels-photo-%d.jpeg?auto=compress&cs=tinysrgb&w=1200"
                .formatted(id, id);
    }

    private static Imagen imagen(String titulo, int id) {
        return new Imagen(titulo, foto(id));
    }

    private static Caracteristica wifi() {
        return new Caracteristica("WiFi", ICONOS + "93/93158.png");
    }

    private static Caracteristica cocina() {
        return new Caracteristica("Cocina equipada", ICONOS + "1046/1046857.png");
    }

    private static Caracteristica estacionamiento() {
        return new Caracteristica("Estacionamiento", ICONOS + "2554/2554978.png");
    }

    private static Caracteristica aire() {
        return new Caracteristica("Aire acondicionado", ICONOS + "911/911409.png");
    }

    private static Caracteristica tv() {
        return new Caracteristica("Smart TV", ICONOS + "2503/2503644.png");
    }

    private static Caracteristica calefaccion() {
        return new Caracteristica("Calefacción", ICONOS + "1684/1684375.png");
    }

    private static Caracteristica montana() {
        return new Caracteristica("Vista a la montaña", ICONOS + "1024/1024651.png");
    }

    private static Caracteristica piscina() {
        return new Caracteristica("Piscina", ICONOS + "2784/2784593.png");
    }

    private static Caracteristica parrilla() {
        return new Caracteristica("Parrilla", ICONOS + "1142/1142755.png");
    }

    private static Caracteristica vistaAlMar() {
        return new Caracteristica("Vista al mar", ICONOS + "2664/2664593.png");
    }
}
