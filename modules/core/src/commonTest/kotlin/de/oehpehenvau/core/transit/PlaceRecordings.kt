package de.oehpehenvau.core.transit

/**
 * Answers of Transitous, recorded on 2026-12-11 and cut down to what the tests need. Numbers are
 * kept as the source writes them, e.g. `5.252498E1`.
 */
object PlaceRecordings {

  /** `/api/v1/geocode?text=Berlin Hbf&language=de`, the first two of ten matches. */
  const val BERLIN_HBF =
    """[{"type":"STOP","name":"Berlin Hauptbahnhof","id":"at-Railway-Current-Reference-Data-2026_de:11000:900003200:1:51","lat":5.252498E1,"lon":1.3369114000000001E1,"level":-2E0,"country":"DE","zip":"10557","tz":"Europe/Berlin","areas":[{"name":"Deutschland","adminLevel":2E0,"matched":false,"unique":false,"default":false},{"name":"Berlin","adminLevel":4E0,"matched":false,"unique":true,"default":true},{"name":"Mitte","adminLevel":9E0,"matched":false,"unique":false,"default":false},{"name":"Moabit","adminLevel":1E1,"matched":false,"unique":false,"default":false}],"score":-3.047844696044922E1,"modes":["HIGHSPEED_RAIL","LONG_DISTANCE","COACH","NIGHT_RAIL","REGIONAL_RAIL","SUBURBAN","SUBWAY","TRAM","BUS"],"importance":4.614212363958359E-2},{"type":"PLACE","category":"hostel_16","name":"A&O Berlin Hauptbahnhof","id":"way/423971811","lat":5.25288704E1,"lon":1.33636863E1,"country":"DE","zip":"10557","tz":"Europe/Berlin","areas":[{"name":"Deutschland","adminLevel":2E0,"matched":false,"unique":false,"default":false},{"name":"Berlin","adminLevel":4E0,"matched":false,"unique":true,"default":true},{"name":"Mitte","adminLevel":9E0,"matched":false,"unique":false,"default":false},{"name":"Moabit","adminLevel":1E1,"matched":false,"unique":false,"default":false}],"score":-2.475E1}]"""

  /** `/api/v1/geocode?text=Invalidenstraße 50 Berlin&language=de`, the first of ten matches. */
  const val INVALIDENSTRASSE_50 =
    """[{"type":"ADDRESS","name":"Invalidenstraße 50-51","id":"","lat":5.2528161E1,"lon":1.33730123E1,"street":"Invalidenstraße","houseNumber":"50-51","country":"DE","zip":"10557","tz":"Europe/Berlin","areas":[{"name":"Deutschland","adminLevel":2E0,"matched":false,"unique":false,"default":false},{"name":"Berlin","adminLevel":4E0,"matched":true,"unique":true,"default":true},{"name":"Mitte","adminLevel":9E0,"matched":false,"unique":false,"default":false},{"name":"Moabit","adminLevel":1E1,"matched":false,"unique":false,"default":false}],"score":-3.100395965576172E1}]"""

  /** `/api/v1/geocode?text=xqzjvwpk qqq&language=de`. */
  const val NO_MATCH = """[]"""
}

/** Answers of `/api/v6/map/stops`, recorded on 2026-12-11. */
object StopRecordings {

  /** The center of [AROUND_BERLIN_HBF]: Berlin Hauptbahnhof, as the place search finds it. */
  val BERLIN_HBF = Position(52.52498, 13.369114)

  /**
   * `/api/v6/map/stops?grouped=true` for the box around 300 m of [BERLIN_HBF]: the station's 67
   * platforms and feeds merged into one stop.
   */
  const val AROUND_BERLIN_HBF =
    """[{"name":"Clara-Jaschke-Str. (Berlin)","stopId":"de-VBB_de:11000:900003255::3","importance":1.6149556904565543E-4,"lat":5.2525146484375E1,"lon":1.336622428894043E1,"tz":"Europe/Berlin","description":"Tramsteig Clara-Jaschke-Straße vor Invalidenstraße","vertexType":"TRANSIT","modes":["TRAM"]},{"name":"Berlin Hauptbahnhof","stopId":"at-Railway-Current-Reference-Data-2026_de:11000:900003200:1:51","importance":4.614212363958359E-2,"lat":5.252497863769531E1,"lon":1.336911392211914E1,"level":-2E0,"tz":"Europe/Berlin","vertexType":"TRANSIT","modes":["HIGHSPEED_RAIL","LONG_DISTANCE","COACH","NIGHT_RAIL","REGIONAL_RAIL","SUBURBAN","SUBWAY","TRAM","BUS"]},{"name":"Katharina-Paulus-Str. (Berlin)","stopId":"de-VBB_de:11000:900003301::1","importance":6.0692254919558764E-5,"lat":5.252236557006836E1,"lon":1.3366896629333496E1,"tz":"Europe/Berlin","description":"Bushalt Alt-Moabit vor Katharina-Paulus-Straße","vertexType":"TRANSIT","modes":["BUS"]},{"name":"Lehrter Str./Invalidenstr. (Berlin)","stopId":"de-VBB_de:11000:900001204::1","importance":1.0776812268886715E-4,"lat":5.252579116821289E1,"lon":1.3365279197692871E1,"tz":"Europe/Berlin","description":"Bushalt Lehrter Straße hinter Invalidenstraße","vertexType":"TRANSIT","modes":["BUS"]}]"""
}
