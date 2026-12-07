package com.supmti.securepro

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

// Adaptateur pour afficher la liste des offres de recrutement
class OffreAdapter(
    private var offres: List<Offre>,
    private val peutSupprimer: Boolean = true,
    private val onSupprimerClick: (Offre) -> Unit,
    private val onOffreClick: (Offre) -> Unit = {}
) : RecyclerView.Adapter<OffreAdapter.OffreViewHolder>() {

    // ViewHolder contenant les vues d'une carte d'offre
    class OffreViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvIntituleOffre: TextView = itemView.findViewById(R.id.tvIntituleOffre)
        val tvStatutOffre: TextView = itemView.findViewById(R.id.tvStatutOffre)
        val tvEntrepriseLieu: TextView = itemView.findViewById(R.id.tvEntrepriseLieu)
        val tvDetailsOffre: TextView = itemView.findViewById(R.id.tvDetailsOffre)
        val tvDateOffre: TextView = itemView.findViewById(R.id.tvDateOffre)
        val tvNombrePostesOffre: TextView = itemView.findViewById(R.id.tvNombrePostesOffre)
        val btnSupprimerOffre: ImageButton = itemView.findViewById(R.id.btnSupprimerOffre)
    }

    // Crée la vue d'une ligne à partir de item_offre.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OffreViewHolder {
        val vue = LayoutInflater.from(parent.context).inflate(R.layout.item_offre, parent, false)
        return OffreViewHolder(vue)
    }

    // Remplit les données de l'offre dans la carte
    override fun onBindViewHolder(holder: OffreViewHolder, position: Int) {
        val offre = offres[position]
        val context = holder.itemView.context
        holder.itemView.setOnClickListener { onOffreClick(offre) }

        holder.tvIntituleOffre.text = offre.intitule
        holder.tvEntrepriseLieu.text = "${offre.entreprise} • ${offre.lieu}"
        holder.tvDetailsOffre.text = context.getString(
            R.string.format_offre_details,
            offre.typeContrat,
            offre.regime,
            offre.salaireMin,
            offre.salaireMax
        )
        holder.tvDateOffre.text = context.getString(R.string.format_date_debut, offre.datePriseFonction)
        holder.tvNombrePostesOffre.text = context.getString(R.string.format_postes, offre.nombrePostes)

        // Couleur et texte du badge selon le statut de l'offre
        when (offre.statut) {
            StatutOffre.PUBLIEE -> {
                holder.tvStatutOffre.setText(R.string.statut_publiee)
                holder.tvStatutOffre.setTextColor(ContextCompat.getColor(context, R.color.vert_statut))
                holder.tvStatutOffre.backgroundTintList = ContextCompat.getColorStateList(context, R.color.vert_fond)
            }
            StatutOffre.BROUILLON -> {
                holder.tvStatutOffre.setText(R.string.statut_brouillon)
                holder.tvStatutOffre.setTextColor(ContextCompat.getColor(context, R.color.orange_statut))
                holder.tvStatutOffre.backgroundTintList = ContextCompat.getColorStateList(context, R.color.orange_fond)
            }
            StatutOffre.CLOTUREE -> {
                holder.tvStatutOffre.setText(R.string.statut_cloturee)
                holder.tvStatutOffre.setTextColor(ContextCompat.getColor(context, R.color.rouge_statut))
                holder.tvStatutOffre.backgroundTintList = ContextCompat.getColorStateList(context, R.color.rouge_fond)
            }
        }

        // Bouton et appui long de suppression (masqués pour le rôle Agent)
        if (peutSupprimer) {
            holder.btnSupprimerOffre.visibility = View.VISIBLE
            holder.btnSupprimerOffre.setOnClickListener {
                onSupprimerClick(offre)
            }
            holder.itemView.setOnLongClickListener {
                onSupprimerClick(offre)
                true
            }
        } else {
            holder.btnSupprimerOffre.visibility = View.GONE
            holder.itemView.setOnLongClickListener(null)
        }
    }

    // Retourne le nombre total d'offres
    override fun getItemCount(): Int {
        return offres.size
    }

    // Met à jour la liste affichée
    fun mettreAJour(nouvelleListe: List<Offre>) {
        offres = nouvelleListe
        notifyDataSetChanged()
    }
}
