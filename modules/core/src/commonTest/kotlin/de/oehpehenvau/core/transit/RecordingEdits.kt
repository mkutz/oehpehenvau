package de.oehpehenvau.core.transit

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

/**
 * [plan], a recorded answer of `/api/v6/plan`, with the fields [changes] set in leg [leg] of
 * itinerary [itinerary], for cases the recordings lack.
 */
fun editLeg(
  plan: String,
  itinerary: Int,
  leg: Int,
  changes: Map<String, JsonElement>,
): String {
  val answer = Json.parseToJsonElement(plan).jsonObject
  val itineraries = answer.getValue("itineraries").jsonArray
  val legs = itineraries[itinerary].jsonObject.getValue("legs").jsonArray
  val edited = JsonObject(legs[leg].jsonObject + changes)
  val newItinerary =
    JsonObject(
      itineraries[itinerary].jsonObject +
        ("legs" to JsonArray(legs.toMutableList().apply { set(leg, edited) }))
    )
  return JsonObject(
      answer +
        ("itineraries" to
          JsonArray(itineraries.toMutableList().apply { set(itinerary, newItinerary) }))
    )
    .toString()
}

/** The object [field] of leg [leg] of itinerary [itinerary] of [plan], to edit for [editLeg]. */
fun legObject(plan: String, itinerary: Int, leg: Int, field: String): JsonObject =
  Json.parseToJsonElement(plan)
    .jsonObject
    .getValue("itineraries")
    .jsonArray[itinerary]
    .jsonObject
    .getValue("legs")
    .jsonArray[leg]
    .jsonObject
    .getValue(field)
    .jsonObject

/** [value] as a JSON value for [editLeg]. */
fun json(value: Any): JsonElement =
  when (value) {
    is String -> JsonPrimitive(value)
    is Boolean -> JsonPrimitive(value)
    is Number -> JsonPrimitive(value)
    else -> error("No JSON for $value")
  }
