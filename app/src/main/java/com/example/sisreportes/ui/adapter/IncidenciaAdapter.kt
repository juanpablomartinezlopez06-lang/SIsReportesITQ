package com.example.sisreportes.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.sisreportes.R
import com.example.sisreportes.model.Incidencia
import com.example.sisreportes.utils.ImageUtils
import com.example.sisreportes.utils.ThemeHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class IncidenciaAdapter(
    private var lista: List<Incidencia> = emptyList(),
    private val onItemClick: (Incidencia) -> Unit
) : RecyclerView.Adapter<IncidenciaAdapter.IncidenciaViewHolder>() {

    fun updateData(nuevaLista: List<Incidencia>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IncidenciaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_incidencia, parent, false)
        return IncidenciaViewHolder(view)
    }

    override fun onBindViewHolder(holder: IncidenciaViewHolder, position: Int) {
        holder.bind(lista[position])
    }

    override fun getItemCount(): Int = lista.size

    inner class IncidenciaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivFotoThumbnail: ImageView = itemView.findViewById(R.id.ivFotoThumbnail)
        private val tvTitulo: TextView = itemView.findViewById(R.id.tvTitulo)
        private val tvEdificio: TextView = itemView.findViewById(R.id.tvEdificio)
        private val tvPrioridad: TextView = itemView.findViewById(R.id.tvPrioridad)
        private val tvEstatus: TextView = itemView.findViewById(R.id.tvEstatus)
        private val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)

        fun bind(incidencia: Incidencia) {
            tvTitulo.text = incidencia.titulo

            // Si el reporte fue eliminado por administración, mostrar señal de alerta al lado de la ubicación
            if (incidencia.eliminadoPorAdmin || incidencia.estatus == Incidencia.ESTATUS_ELIMINADO) {
                tvEdificio.text = "📍 ${incidencia.edificio}  ⚠️ Eliminación de reporte"
                tvEstatus.text = "⚠️ Eliminado"
            } else {
                tvEdificio.text = "📍 ${incidencia.edificio}"
                tvEstatus.text = incidencia.estatus
            }

            tvPrioridad.text = incidencia.prioridad

            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            tvFecha.text = sdf.format(Date(incidencia.getTimestampLong()))

            // Cargar imagen
            val fotoUrl = incidencia.fotos.firstOrNull()
            ImageUtils.cargarImagen(ivFotoThumbnail, fotoUrl)

            val isDark = ThemeHelper.isDarkModeEnabled(itemView.context)

            // Formato visual para Estatus adaptado a Modo Oscuro y Claro
            when (incidencia.estatus) {
                Incidencia.ESTATUS_PENDIENTE -> {
                    val bg = if (isDark) "#7F1D1D" else "#FEE2E2"
                    val textColor = if (isDark) "#FCA5A5" else "#991B1B"
                    tvEstatus.setBackgroundColor(Color.parseColor(bg))
                    tvEstatus.setTextColor(Color.parseColor(textColor))
                }
                Incidencia.ESTATUS_EN_PROCESO -> {
                    val bg = if (isDark) "#78350F" else "#FEF3C7"
                    val textColor = if (isDark) "#FDE68A" else "#92400E"
                    tvEstatus.setBackgroundColor(Color.parseColor(bg))
                    tvEstatus.setTextColor(Color.parseColor(textColor))
                }
                Incidencia.ESTATUS_RESUELTO -> {
                    val bg = if (isDark) "#064E3B" else "#D1FAE5"
                    val textColor = if (isDark) "#A7F3D0" else "#065F46"
                    tvEstatus.setBackgroundColor(Color.parseColor(bg))
                    tvEstatus.setTextColor(Color.parseColor(textColor))
                }
                Incidencia.ESTATUS_ELIMINADO -> {
                    val bg = if (isDark) "#7F1D1D" else "#FEE2E2"
                    val textColor = if (isDark) "#FCA5A5" else "#991B1B"
                    tvEstatus.setBackgroundColor(Color.parseColor(bg))
                    tvEstatus.setTextColor(Color.parseColor(textColor))
                }
            }

            // Formato visual para Prioridad adaptado a Modo Oscuro y Claro
            when (incidencia.prioridad) {
                Incidencia.PRIORIDAD_ALTA -> {
                    val bg = if (isDark) "#7F1D1D" else "#FEE2E2"
                    val textColor = if (isDark) "#FCA5A5" else "#991B1B"
                    tvPrioridad.setBackgroundColor(Color.parseColor(bg))
                    tvPrioridad.setTextColor(Color.parseColor(textColor))
                }
                Incidencia.PRIORIDAD_MEDIA -> {
                    val bg = if (isDark) "#78350F" else "#FFEDD5"
                    val textColor = if (isDark) "#FDE68A" else "#C2410C"
                    tvPrioridad.setBackgroundColor(Color.parseColor(bg))
                    tvPrioridad.setTextColor(Color.parseColor(textColor))
                }
                else -> {
                    val bg = if (isDark) "#334155" else "#F3F4F6"
                    val textColor = if (isDark) "#F8FAFC" else "#4B5563"
                    tvPrioridad.setBackgroundColor(Color.parseColor(bg))
                    tvPrioridad.setTextColor(Color.parseColor(textColor))
                }
            }

            itemView.setOnClickListener {
                onItemClick(incidencia)
            }
        }
    }
}
