package com.sasanya.mygame.data.local

import android.content.Context
import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class LocalGameState(
    val profile: UserProfile,
    val pets: List<Pet>,
    val likedIds: Set<String>,
    val skippedIds: Set<String>,
)

class LocalPetStore(
    context: Context,
) {
    private val file = File(context.filesDir, "game_state.json")

    fun load(): LocalGameState? {
        if (!file.exists()) return null
        val json = JSONObject(file.readText())
        val profileJson = json.getJSONObject("profile")
        val petsJson = json.getJSONArray("pets")
        return LocalGameState(
            profile = UserProfile(
                id = profileJson.getString("id"),
                displayName = profileJson.getString("displayName"),
                regionCode = profileJson.getString("regionCode"),
                coins = profileJson.getInt("coins"),
                petLimit = profileJson.optInt("petLimit", 2),
                photoLimitPerPet = profileJson.optInt("photoLimitPerPet", 5),
                registered = profileJson.optBoolean("registered", true),
            ),
            pets = buildList {
                for (index in 0 until petsJson.length()) {
                    add(petsJson.getJSONObject(index).toPet())
                }
            },
            likedIds = json.getJSONArray("likedIds").toStringSet(),
            skippedIds = json.getJSONArray("skippedIds").toStringSet(),
        )
    }

    fun save(state: LocalGameState) {
        val json = JSONObject()
            .put(
                "profile",
                JSONObject()
                    .put("id", state.profile.id)
                    .put("displayName", state.profile.displayName)
                    .put("regionCode", state.profile.regionCode)
                    .put("coins", state.profile.coins)
                    .put("petLimit", state.profile.petLimit)
                    .put("photoLimitPerPet", state.profile.photoLimitPerPet)
                    .put("registered", state.profile.registered),
            )
            .put("pets", JSONArray().also { array ->
                state.pets.forEach { pet -> array.put(pet.toJson()) }
            })
            .put("likedIds", JSONArray(state.likedIds.toList()))
            .put("skippedIds", JSONArray(state.skippedIds.toList()))
        file.writeText(json.toString())
    }

    private fun Pet.toJson(): JSONObject {
        return JSONObject()
            .put("id", id)
            .put("ownerId", ownerId)
            .put("name", name)
            .put("species", species)
            .put("bio", bio)
            .put("photoPaths", JSONArray(photoPaths))
            .put("rating", rating)
            .put("isOwnedByCurrentUser", isOwnedByCurrentUser)
            .put("regionCode", regionCode)
    }

    private fun JSONObject.toPet(): Pet {
        val photos = getJSONArray("photoPaths")
        return Pet(
            id = getString("id"),
            ownerId = getString("ownerId"),
            name = getString("name"),
            species = getString("species"),
            bio = getString("bio"),
            photoPaths = buildList {
                for (index in 0 until photos.length()) {
                    add(photos.getString(index))
                }
            },
            rating = getInt("rating"),
            isOwnedByCurrentUser = getBoolean("isOwnedByCurrentUser"),
            regionCode = optString("regionCode", "RU"),
        )
    }

    private fun JSONArray.toStringSet(): Set<String> {
        return buildSet {
            for (index in 0 until length()) {
                add(getString(index))
            }
        }
    }
}
