package ec.edu.istg.dispositivos

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private var modoCuadricula = false
    private lateinit var rvDispositivos: RecyclerView
    private lateinit var btnModo: Button
    private lateinit var adapter: DispositivoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        if (savedInstanceState != null) {
            modoCuadricula = savedInstanceState.getBoolean("modo_cuadricula", false)
        }

        rvDispositivos = findViewById(R.id.rvDispositivos)
        btnModo = findViewById(R.id.btnModo)
        val etNuevo = findViewById<EditText>(R.id.etNuevo)
        val btnAgregar = findViewById<Button>(R.id.btnAgregar)

        val listaMutable = Catalogo.dispositivos.toMutableList()

        adapter = DispositivoAdapter(
            datos = listaMutable,
            alTocar = { dispositivo ->
                val intent = Intent(this, DetalleDispositivoActivity::class.java).apply {
                    putExtra("NOMBRE", dispositivo.nombre)
                    putExtra("DESCRIPCION", dispositivo.descripcion)
                    putExtra("ICONO", dispositivo.icono)
                }
                startActivity(intent)
            }
        )

        rvDispositivos.adapter = adapter
        aplicarModo()

        btnModo.setOnClickListener {
            modoCuadricula = !modoCuadricula
            aplicarModo()
        }

        btnAgregar.setOnClickListener {
            val nombre = etNuevo.text.toString().trim()
            if (nombre.isNotEmpty()) {
                val nuevo = Dispositivo(
                    nombre = nombre,
                    descripcion = getString(R.string.descripcion_nueva),
                    icono = android.R.drawable.ic_menu_compass
                )
                adapter.agregar(nuevo)
                rvDispositivos.scrollToPosition(0)
                etNuevo.text.clear()
            } else {
                Toast.makeText(this, "Escribe un nombre", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun aplicarModo() {
        if (modoCuadricula) {
            val columnas = resources.getInteger(R.integer.columnas)
            rvDispositivos.layoutManager = GridLayoutManager(this, columnas)
            btnModo.text = getString(R.string.ver_lista)
        } else {
            rvDispositivos.layoutManager = LinearLayoutManager(this)
            btnModo.text = getString(R.string.ver_cuadricula)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("modo_cuadricula", modoCuadricula)
    }
}