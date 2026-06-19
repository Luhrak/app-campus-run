package de.hsfl.lukas_sara.campusrun

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

class MainActivity : AppCompatActivity() {

    val vm: ViewModel by viewModels()
    private lateinit var locationClient: FusedLocationProviderClient
    private val locationPermissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            if (it) {
                startLocation()
            } else Toast.makeText(this, R.string.tst_fine_loc_req, Toast.LENGTH_LONG).show()
        }
    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationRes: LocationResult) {
            super.onLocationResult(locationRes)
            locationRes.lastLocation?.let {
                // Aktuelle Position ins View Model speichern
                vm.setLocation(it)
            }
        }
    }


    fun startLocation() {
        when {
            // Checken ob Berrechtigungen erteilt sind
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {

                // Starte Position updates alle 1000ms
                val locationRequest =
                    LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000).build()
                locationClient.requestLocationUpdates(locationRequest, locationCallback, null)
            }

            // Wenn nicht berrechtigt aber braucht dann gibts einen Alert mit Erklärung
            ActivityCompat.shouldShowRequestPermissionRationale(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) -> {
                showPermissionsExplanation()
            }

            // Sonst Berrechtigungen Anfordern (Android Menü mit Fine/Corse Auswahl)
            else -> {
                locationPermissionRequest.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }


    fun stopLocationUpdates() {
        locationClient.removeLocationUpdates(locationCallback)
    }


    private fun showPermissionsExplanation() {
        AlertDialog.Builder(this).setTitle(R.string.alrt_fine_loc_req_heading)
            .setMessage(R.string.alrt_fine_loc_req)
            .setPositiveButton(R.string.to_settings) { _, _ ->
                openAppSettings()
                //locationPermissionRequest.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }.setNegativeButton(R.string.cancel) { dialog, _ ->
                dialog.dismiss()
            }.show()
    }


    private fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        startActivity(intent)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        locationClient = LocationServices.getFusedLocationProviderClient(this)
    }
}