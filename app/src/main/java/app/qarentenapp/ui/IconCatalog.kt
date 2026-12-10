package app.qarentenapp.ui

import app.qarentenapp.R
import app.qarentenapp.t

/** Ícono de grupo: un glifo de la fuente Material Icons (incluida en la app). */
data class IconDef(val key: String, val label: String, val category: String, val glyph: String, val keywords: String)

/** Catálogo de íconos para los grupos (110), por categoría. Generado a partir de la fuente. */
private var iconCache: Pair<String, List<IconDef>>? = null

val IconCatalog: List<IconDef>
    get() {
        val loc = app.qarentenapp.Lang.ctx().resources.configuration.locales[0].toLanguageTag()
        iconCache?.let { if (it.first == loc) return it.second }
        return buildIcons().also { iconCache = loc to it }
    }

private fun buildIcons(): List<IconDef> = listOf(
    IconDef("work", t(R.string.icon_work), t(R.string.iconcat_work), "\ue8f9", "trabajo oficina laburo"),
    IconDef("business_center", t(R.string.icon_business_center), t(R.string.iconcat_work), "\ueb3f", "oficina negocio empresa"),
    IconDef("computer", t(R.string.icon_computer), t(R.string.iconcat_work), "\ue30a", "pc compu notebook"),
    IconDef("description", t(R.string.icon_description), t(R.string.iconcat_work), "\ue873", "documento archivo"),
    IconDef("school", t(R.string.icon_school), t(R.string.iconcat_work), "\ue80c", "escuela estudio facultad educacion curso"),
    IconDef("menu_book", t(R.string.icon_menu_book), t(R.string.iconcat_work), "\uea19", "libro lectura"),
    IconDef("calculate", t(R.string.icon_calculate), t(R.string.iconcat_work), "\uea5f", "calculadora cuentas"),
    IconDef("event", t(R.string.icon_event), t(R.string.iconcat_work), "\ue878", "calendario agenda"),
    IconDef("code", t(R.string.icon_code), t(R.string.iconcat_work), "\ue86f", "programacion desarrollo dev codigo"),
    IconDef("science", t(R.string.icon_science), t(R.string.iconcat_work), "\uea4b", "ciencia laboratorio"),
    IconDef("translate", t(R.string.icon_translate), t(R.string.iconcat_work), "\ue8e2", "idioma traductor ingles"),
    IconDef("chat", t(R.string.icon_chat), t(R.string.iconcat_comm), "\ue0b7", "chat mensajes mensajeria"),
    IconDef("forum", t(R.string.icon_forum), t(R.string.iconcat_comm), "\ue0bf", "foro comunidad"),
    IconDef("email", t(R.string.icon_email), t(R.string.iconcat_comm), "\ue0be", "correo mail email"),
    IconDef("phone", t(R.string.icon_phone), t(R.string.iconcat_comm), "\ue0cd", "telefono llamadas"),
    IconDef("groups", t(R.string.icon_groups), t(R.string.iconcat_comm), "\uf233", "sociales social redes amigos personas"),
    IconDef("video_call", t(R.string.icon_video_call), t(R.string.iconcat_comm), "\ue070", "videollamada reunion meet zoom"),
    IconDef("sms", t(R.string.icon_sms), t(R.string.iconcat_comm), "\ue625", "sms mensajes texto"),
    IconDef("photo_camera", t(R.string.icon_photo_camera), t(R.string.iconcat_media), "\ue412", "camara fotos nikon canon"),
    IconDef("image", t(R.string.icon_image), t(R.string.iconcat_media), "\ue3f4", "imagenes imagen fotos galeria"),
    IconDef("photo_library", t(R.string.icon_photo_library), t(R.string.iconcat_media), "\ue413", "galeria album"),
    IconDef("movie", t(R.string.icon_movie), t(R.string.iconcat_media), "\ue02c", "video videos peliculas cine streaming"),
    IconDef("videocam", t(R.string.icon_videocam), t(R.string.iconcat_media), "\ue04b", "filmar grabar"),
    IconDef("music_note", t(R.string.icon_music_note), t(R.string.iconcat_media), "\ue405", "musica canciones"),
    IconDef("headphones", t(R.string.icon_headphones), t(R.string.iconcat_media), "\uf01f", "audio auriculares sonido"),
    IconDef("mic", t(R.string.icon_mic), t(R.string.iconcat_media), "\ue029", "microfono grabadora voz"),
    IconDef("podcasts", t(R.string.icon_podcasts), t(R.string.iconcat_media), "\uf048", "podcast"),
    IconDef("live_tv", t(R.string.icon_live_tv), t(R.string.iconcat_media), "\ue639", "tv television series"),
    IconDef("radio", t(R.string.icon_radio), t(R.string.iconcat_media), "\ue03e", "radio"),
    IconDef("shopping_cart", t(R.string.icon_shopping_cart), t(R.string.iconcat_money), "\ue8cc", "shopping compras tienda carrito"),
    IconDef("shopping_bag", t(R.string.icon_shopping_bag), t(R.string.iconcat_money), "\uf1cc", "bolsa ropa moda"),
    IconDef("local_grocery_store", t(R.string.icon_local_grocery_store), t(R.string.iconcat_money), "\ue547", "super supermercado almacen"),
    IconDef("storefront", t(R.string.icon_storefront), t(R.string.iconcat_money), "\uea12", "tienda negocio local"),
    IconDef("account_balance", t(R.string.icon_account_balance), t(R.string.iconcat_money), "\ue84f", "banco bancos finanzas"),
    IconDef("credit_card", t(R.string.icon_credit_card), t(R.string.iconcat_money), "\ue870", "tarjeta credito"),
    IconDef("wallet", t(R.string.icon_wallet), t(R.string.iconcat_money), "\uf8ff", "billetera wallet"),
    IconDef("payments", t(R.string.icon_payments), t(R.string.iconcat_money), "\uef63", "pagos dinero plata"),
    IconDef("savings", t(R.string.icon_savings), t(R.string.iconcat_money), "\ue2eb", "ahorro alcancia inversiones"),
    IconDef("currency_exchange", t(R.string.icon_currency_exchange), t(R.string.iconcat_money), "\ueb70", "cambio dolar cripto"),
    IconDef("receipt", t(R.string.icon_receipt), t(R.string.iconcat_money), "\ue8b0", "ticket factura recibo"),
    IconDef("local_offer", t(R.string.icon_local_offer), t(R.string.iconcat_money), "\ue54e", "oferta descuento cupon"),
    IconDef("sell", t(R.string.icon_sell), t(R.string.iconcat_money), "\uf05b", "venta vender"),
    IconDef("map", t(R.string.icon_map), t(R.string.iconcat_travel), "\ue55b", "gps mapa mapas ubicacion"),
    IconDef("navigation", t(R.string.icon_navigation), t(R.string.iconcat_travel), "\ue55d", "navegacion gps"),
    IconDef("flight", t(R.string.icon_flight), t(R.string.iconcat_travel), "\ue539", "viajes avion vuelo"),
    IconDef("directions_car", t(R.string.icon_directions_car), t(R.string.iconcat_travel), "\ue531", "auto coche"),
    IconDef("directions_bus", t(R.string.icon_directions_bus), t(R.string.iconcat_travel), "\ue530", "colectivo bus transporte"),
    IconDef("train", t(R.string.icon_train), t(R.string.iconcat_travel), "\ue570", "tren subte"),
    IconDef("local_taxi", t(R.string.icon_local_taxi), t(R.string.iconcat_travel), "\ue559", "taxi remis uber"),
    IconDef("two_wheeler", t(R.string.icon_two_wheeler), t(R.string.iconcat_travel), "\ue9f9", "moto"),
    IconDef("local_gas_station", t(R.string.icon_local_gas_station), t(R.string.iconcat_travel), "\ue546", "nafta combustible"),
    IconDef("hotel", t(R.string.icon_hotel), t(R.string.iconcat_travel), "\ue53a", "hotel alojamiento"),
    IconDef("luggage", t(R.string.icon_luggage), t(R.string.iconcat_travel), "\uf235", "valija equipaje turismo"),
    IconDef("public", t(R.string.icon_public), t(R.string.iconcat_travel), "\ue80b", "internet web mundo navegador"),
    IconDef("fitness_center", t(R.string.icon_fitness_center), t(R.string.iconcat_health), "\ueb43", "gym gimnasio pesas fitness"),
    IconDef("directions_run", t(R.string.icon_directions_run), t(R.string.iconcat_health), "\ue566", "correr running deporte"),
    IconDef("hiking", t(R.string.icon_hiking), t(R.string.iconcat_health), "\ue50a", "trekking caminar"),
    IconDef("pool", t(R.string.icon_pool), t(R.string.iconcat_health), "\ueb48", "natacion pileta"),
    IconDef("sports_soccer", t(R.string.icon_sports_soccer), t(R.string.iconcat_health), "\uea2f", "futbol"),
    IconDef("sports_basketball", t(R.string.icon_sports_basketball), t(R.string.iconcat_health), "\uea26", "basquet"),
    IconDef("sports_tennis", t(R.string.icon_sports_tennis), t(R.string.iconcat_health), "\uea32", "tenis padel"),
    IconDef("favorite", t(R.string.icon_favorite), t(R.string.iconcat_health), "\ue87d", "salud corazon favoritos"),
    IconDef("local_hospital", t(R.string.icon_local_hospital), t(R.string.iconcat_health), "\ue548", "hospital medico salud"),
    IconDef("medication", t(R.string.icon_medication), t(R.string.iconcat_health), "\uf033", "remedios farmacia"),
    IconDef("spa", t(R.string.icon_spa), t(R.string.iconcat_health), "\ueb4c", "spa belleza"),
    IconDef("self_improvement", t(R.string.icon_self_improvement), t(R.string.iconcat_health), "\uea78", "meditacion yoga bienestar"),
    IconDef("psychology", t(R.string.icon_psychology), t(R.string.iconcat_health), "\uea4a", "mente psicologia"),
    IconDef("home", t(R.string.icon_home), t(R.string.iconcat_home), "\ue88a", "casa hogar domotica"),
    IconDef("lightbulb", t(R.string.icon_lightbulb), t(R.string.iconcat_home), "\ue0f0", "ideas luz"),
    IconDef("kitchen", t(R.string.icon_kitchen), t(R.string.iconcat_home), "\ueb47", "cocina"),
    IconDef("restaurant", t(R.string.icon_restaurant), t(R.string.iconcat_home), "\ue56c", "comida restaurante delivery"),
    IconDef("delivery_dining", t(R.string.icon_delivery_dining), t(R.string.iconcat_home), "\uea72", "delivery pedidos"),
    IconDef("local_shipping", t(R.string.icon_local_shipping), t(R.string.iconcat_home), "\ue558", "envios paquetes correo"),
    IconDef("local_cafe", t(R.string.icon_local_cafe), t(R.string.iconcat_home), "\ue541", "cafe"),
    IconDef("pets", t(R.string.icon_pets), t(R.string.iconcat_home), "\ue91d", "mascotas perro gato"),
    IconDef("child_care", t(R.string.icon_child_care), t(R.string.iconcat_home), "\ueb41", "bebe chicos hijos"),
    IconDef("yard", t(R.string.icon_yard), t(R.string.iconcat_home), "\uf089", "jardin plantas"),
    IconDef("apartment", t(R.string.icon_apartment), t(R.string.iconcat_home), "\uea40", "edificio consorcio"),
    IconDef("church", t(R.string.icon_church), t(R.string.iconcat_home), "\ueaae", "iglesia religion"),
    IconDef("build", t(R.string.icon_build), t(R.string.iconcat_tools), "\ue869", "herramientas utilidades"),
    IconDef("settings", t(R.string.icon_settings), t(R.string.iconcat_tools), "\ue8b8", "ajustes sistema configuracion"),
    IconDef("security", t(R.string.icon_security), t(R.string.iconcat_tools), "\ue32a", "seguridad antivirus vpn"),
    IconDef("lock", t(R.string.icon_lock), t(R.string.iconcat_tools), "\ue897", "privado bloqueo"),
    IconDef("storage", t(R.string.icon_storage), t(R.string.iconcat_tools), "\ue1db", "almacenamiento archivos"),
    IconDef("cloud", t(R.string.icon_cloud), t(R.string.iconcat_tools), "\ue2bd", "nube drive backup"),
    IconDef("wifi", t(R.string.icon_wifi), t(R.string.iconcat_tools), "\ue63e", "wifi red"),
    IconDef("bluetooth", t(R.string.icon_bluetooth), t(R.string.iconcat_tools), "\ue1a7", "bluetooth"),
    IconDef("devices", t(R.string.icon_devices), t(R.string.iconcat_tools), "\ue1b1", "dispositivos"),
    IconDef("cast", t(R.string.icon_cast), t(R.string.iconcat_tools), "\ue307", "transmitir chromecast"),
    IconDef("settings_remote", t(R.string.icon_settings_remote), t(R.string.iconcat_tools), "\ue8c7", "remoto control"),
    IconDef("terminal", t(R.string.icon_terminal), t(R.string.iconcat_tools), "\ueb8e", "terminal consola root"),
    IconDef("sports_esports", t(R.string.icon_sports_esports), t(R.string.iconcat_fun), "\uea28", "juegos gaming juego"),
    IconDef("casino", t(R.string.icon_casino), t(R.string.iconcat_fun), "\ueb40", "casino dados apuestas"),
    IconDef("extension", t(R.string.icon_extension), t(R.string.iconcat_fun), "\ue87b", "puzzle rompecabezas"),
    IconDef("theater_comedy", t(R.string.icon_theater_comedy), t(R.string.iconcat_fun), "\uea66", "teatro entretenimiento"),
    IconDef("auto_stories", t(R.string.icon_auto_stories), t(R.string.iconcat_fun), "\ue666", "cuentos lectura comics"),
    IconDef("newspaper", t(R.string.icon_newspaper), t(R.string.iconcat_fun), "\ueb81", "noticias diario"),
    IconDef("brush", t(R.string.icon_brush), t(R.string.iconcat_art), "\ue3ae", "adobe edicion pincel arte"),
    IconDef("palette", t(R.string.icon_palette), t(R.string.iconcat_art), "\ue40a", "diseño colores arte"),
    IconDef("design_services", t(R.string.icon_design_services), t(R.string.iconcat_art), "\uf10a", "diseño"),
    IconDef("draw", t(R.string.icon_draw), t(R.string.iconcat_art), "\ue746", "dibujo dibujar"),
    IconDef("folder", t(R.string.icon_folder), t(R.string.iconcat_other), "\ue2c7", "carpeta"),
    IconDef("star", t(R.string.icon_star), t(R.string.iconcat_other), "\ue838", "favoritos estrella"),
    IconDef("push_pin", t(R.string.icon_push_pin), t(R.string.iconcat_other), "\uf10d", "permanente fijo"),
    IconDef("bolt", t(R.string.icon_bolt), t(R.string.iconcat_other), "\uea0b", "rapido next energia"),
    IconDef("auto_awesome", t(R.string.icon_auto_awesome), t(R.string.iconcat_other), "\ue65f", "ia magia"),
    IconDef("smart_toy", t(R.string.icon_smart_toy), t(R.string.iconcat_other), "\uf06c", "ai ia inteligencia artificial robot chatbot"),
    IconDef("hearing", t(R.string.icon_hearing), t(R.string.iconcat_other), "\ue023", "sordo audicion oido"),
    IconDef("sign_language", t(R.string.icon_sign_language), t(R.string.iconcat_other), "\uebe5", "sordo señas"),
    IconDef("ac_unit", t(R.string.icon_ac_unit), t(R.string.iconcat_other), "\ueb3b", "frio congelado"),
)

/** Claves de la beta anterior que cambiaron de nombre. */
private val legacy = mapOf("shopping" to "shopping_bag", "bank" to "account_balance", "camera" to "photo_camera", "music" to "music_note", "games" to "sports_esports", "travel" to "flight")

fun iconDef(key: String): IconDef {
    val k = legacy[key] ?: key
    return IconCatalog.firstOrNull { it.key == k } ?: IconCatalog.first { it.key == "folder" }
}

private fun norm(s: String) = java.text.Normalizer.normalize(s.lowercase(), java.text.Normalizer.Form.NFD)
    .replace(Regex("\\p{M}"), "")

/** Sugiere un ícono según el nombre del grupo ("Juegos" → joystick). */
fun suggestIcon(name: String): String? {
    val words = norm(name).split(Regex("[^a-z0-9]+")).filter { it.length >= 2 }
    if (words.isEmpty()) return null
    var best: IconDef? = null
    var score = 0
    for (d in IconCatalog) {
        val kws = norm(d.keywords + " " + d.label).split(" ")
        val s = words.sumOf { w -> kws.count { k -> k == w || (w.length >= 4 && k.startsWith(w)) || (k.length >= 4 && w.startsWith(k)) } }
        if (s > score) { score = s; best = d }
    }
    return best?.key
}

fun searchIcons(q: String): List<IconDef> {
    val n = norm(q.trim())
    if (n.isEmpty()) return IconCatalog
    return IconCatalog.filter { norm(it.label + " " + it.keywords + " " + it.category + " " + it.key.replace('_', ' ')).contains(n) }
}
