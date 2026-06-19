package de.hsfl.lukas_sara.campusrun

import android.location.Location
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.util.Timer
import java.util.TimerTask

class ViewModel : ViewModel() {

    /*
    Known Issues in App:
    Edit Flag position doesn't visually change the flag on the map (create)
    EditText listener doesn't change go/start button states on time (create/rename)
    Default Flag names numbering is off when deleting elements (create)
    */


    // TIMER
    private var timer = Timer()
    private var startTime: Long = 0
    private var endTime: Long = 0
    private val elapsedTime = MutableLiveData<Long>()
    fun getElapsedTime(): LiveData<Long> = elapsedTime


    // NAME
    private val playerName = MutableLiveData<String>()
    fun getPlayerName(): LiveData<String> = playerName
    fun setPlayerName(string: String) {
        playerName.postValue(string)
    }

    fun validPlayerName(): Boolean {
        return !playerName.value.isNullOrEmpty() || !playerName.value.isNullOrBlank()
    }

    private val nameList = MutableLiveData(mutableListOf<String>())
    fun getNameList() = nameList
    fun setNameToList() {
        if (validPlayerName() && nameList.value?.contains(playerName.value) == false) {
            // Nur 3 Namen Vorschläge speichern
            if ((nameList.value?.size ?: 0) == 5) {
                nameList.value?.removeFirst()
            }
            nameList.value?.add(playerName.value!!)
        }

    }


    // SCORE
    private var scores: MutableLiveData<HashMap<String, Long>> = MutableLiveData(HashMap())

    data class Highscore(val playerName: String, var playerScore: Long)

    private val scoreList = MutableLiveData(mutableListOf<Highscore>())
    fun getScoreList() = scoreList

    private fun addHighscore(name: String, score: Long) {
        val scoresList = scoreList.value ?: mutableListOf()
        scoresList.removeIf { it.playerName == name }
        scoresList.add(Highscore(name, score))
        scoreList.value = scoresList
    }

    fun clearHighscores() {
        scoreList.postValue(mutableListOf())
    }


    // LOCATION
    private val location = MutableLiveData<Location>()
    fun getLocation(): LiveData<Location> = location
    fun setLocation(newLocation: Location) {
        location.postValue(newLocation)
    }

    class Waypoint(var wpLocation: Location, var wpName: String, var wpDone: Boolean = false)

    private val waypointList = MutableLiveData(mutableListOf<Waypoint>())
    fun getWaypointList() = waypointList

    // Wenn ein neuer Run erstellt wird, löschen wir den Alten
    // Falls wir dies abbrechen und erneut spielen, wird diese Version wiedergeherstellt
    private var cachedWaypointList = waypointList.value
    fun validCachedWaypointList(): Boolean {
        return !validRunLength() && !cachedWaypointList.isNullOrEmpty()
    }

    fun useCachedWaypointList() {
        if (validCachedWaypointList()) {
            waypointList.value = cachedWaypointList
        }
    }

    fun isOnCampus(): Boolean {
        val x = (getMapX())
        val y = (getMapY())
        return (0 < x && x < 1 && 0 < y && y < 1)
    }

    fun addWaypoint(longitude: Double, latitude: Double, name: String): Waypoint? {
        val wpList = waypointList.value ?: mutableListOf()
        val loc = Location("").apply { this.latitude = latitude; this.longitude = longitude }
        val newPoint = Waypoint(loc, name)

        // null wenn in Nähe von existierder Flagge, um dies zu erkennen den Nutzer hinzuweisen
        if (wpList.isNotEmpty() && wpList.any { p -> (p.wpLocation.distanceTo(newPoint.wpLocation) <= 10) }) {
            return null
        } else {
            wpList.add(newPoint)
            waypointList.value = wpList
            return newPoint
        }
    }

    fun validRunLength(): Boolean {
        return ((waypointList.value?.size ?: 0) >= 2)
    }

    // Koordinate für die Karte bekommen mit Werten zwischen 0 und 1
    fun getMapY(): Double =
        ((location.value?.latitude ?: 0.0) - TL_LATITUDE) / (BR_LATITUDE - TL_LATITUDE)

    fun getMapX(): Double =
        ((location.value?.longitude ?: 0.0) - TL_LONGITUDE) / (BR_LONGITUDE - TL_LONGITUDE)


    fun clearWaypoints() {
        cachedWaypointList = waypointList.value
        waypointList.postValue(mutableListOf())
    }

    fun markWaypointsDone(playerLocation: Location) {
        for (waypoint in waypointList.value!!) {
            val distace = playerLocation.distanceTo(waypoint.wpLocation)
            if (distace <= 5 && !waypoint.wpDone) {
                waypoint.wpDone = true
                // Erhöhe Flaggen Zähler
                var prevFlagDoneCount = flagDoneCount.value ?: 0
                prevFlagDoneCount++
                flagDoneCount.postValue(prevFlagDoneCount)
                // Addiere Distanz (zwischen letzter und erreichter Position) zur gesamten Distanz
                val oldDistance = runDistance
                val travelDistance = (lastLocation.distanceTo(waypoint.wpLocation))
                val newDistance = (oldDistance + travelDistance)

                runDistance = newDistance
            }
        }
    }


    // Für die Result Statistiken
    private var lastLocation: Location = Location("")
    private var runDistance: Float = 0f
    fun getRunDistance(): Float = runDistance

    private val flagDoneCount = MutableLiveData<Int>()
    fun getFlagDoneCount() = flagDoneCount


    // GAME
    fun startGame() {
        // time
        startTime = System.currentTimeMillis()
        timer = Timer()
        timer.schedule(object : TimerTask() {
            override fun run() {
                endTime = System.currentTimeMillis()
                elapsedTime.postValue(endTime - startTime)
            }
        }, 0, 100)

        // für Distanz & Flaggen Zähler
        lastLocation = location.value ?: Location("")
        flagDoneCount.value = 0
    }

    private var gameWon: Boolean = false
    fun getGameWon() = gameWon
    fun endGame() {
        if (waypointList.value?.all { p -> p.wpDone } == true) {
            gameWon = true
        }

        if (gameWon) {
            // Sobald gestoppt und nicht abgebrochen, speichere die Zeit
            endTime = System.currentTimeMillis()

            // New Highscore
            // Um sicherzustellen, dass der highscore nicht null ist, erstellen wir dieses Scope
            scores.value?.let { highscoreMap ->

                // Wenn Player kein Highscore hat  ODER  jetziger Highscore größer als Player Score  UND  Playername nicht null
                if ((!highscoreMap.any { it.key == playerName.value } || (highscoreMap[playerName.value!!]
                        ?: 0) > (elapsedTime.value ?: 0)) && playerName.value != null) {

                    // Füge Player Score als Highscore hinzu
                    highscoreMap[playerName.value!!] = elapsedTime.value ?: 0
                    addHighscore(playerName.value ?: "", elapsedTime.value ?: 0)
                }
            }
        }
        // Setze den Timer zurück
        timer.cancel()
    }

    fun resetGame() {
        waypointList.value?.let {
            for (thePoint in it) {
                thePoint.wpDone = false
            }
        }
        gameWon = false
    }


    // static
    companion object {
        private const val TL_LATITUDE = 54.778514 // TOP LEFT
        private const val TL_LONGITUDE = 9.442749
        private const val BR_LATITUDE = 54.769009 // BOTTOM RIGHT
        private const val BR_LONGITUDE = 9.464722

        fun toMapY(latitude: Double): Double {
            return ((latitude - TL_LATITUDE) / (BR_LATITUDE - TL_LATITUDE))
        }

        fun toMapX(longitude: Double): Double {
            return ((longitude - TL_LONGITUDE) / (BR_LONGITUDE - TL_LONGITUDE))
        }
    }
}