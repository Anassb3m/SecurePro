package com.supmti.securepro

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class CandidatureAdapter(
    private var candidatures: List<Candidature>,
    private val modeAgence: Boolean,
    private val onClick: (Candidature) -> Unit
) : RecyclerView.Adapter<CandidatureAdapter.CandidatureViewHolder>() {

    class CandidatureViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCandidat: TextView = itemView.findViewById(R.id.tvNomCandidat)
        val tvOffre: TextView = itemView.findViewById(R.id.tvOffreCandidature)
        val tvEntreprise: TextView = itemView.findViewById(R.id.tvEntrepriseCandidature)
        val tvDate: TextView = itemView.findViewById(R.id.tvDateCandidature)
        val tvStatut: TextView = itemView.findViewById(R.id.tvStatutCandidatureCarte)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CandidatureViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_candidature, parent, false)
        return CandidatureViewHolder(view)
    }

    override fun onBindViewHolder(holder: CandidatureViewHolder, position: Int) {
        val candidature = candidatures[position]
        val context = holder.itemView.context
        holder.tvCandidat.visibility = if (modeAgence) View.VISIBLE else View.GONE
        holder.tvCandidat.text = context.getString(
            R.string.format_candidat,
            candidature.agentPrenom,
            candidature.agentNom,
            candidature.agentMatricule
        )
        holder.tvOffre.text = candidature.offreIntitule
        holder.tvEntreprise.text = candidature.entreprise
        holder.tvDate.text = context.getString(R.string.format_candidature_date, candidature.dateCandidature)
        when (candidature.statut) {
            StatutCandidature.EN_ATTENTE -> {
                holder.tvStatut.setText(R.string.statut_candidature_attente)
                holder.tvStatut.setTextColor(ContextCompat.getColor(context, R.color.orange_statut))
                holder.tvStatut.backgroundTintList = ContextCompat.getColorStateList(context, R.color.orange_fond)
            }
            StatutCandidature.ACCEPTEE -> {
                holder.tvStatut.setText(R.string.statut_candidature_acceptee)
                holder.tvStatut.setTextColor(ContextCompat.getColor(context, R.color.vert_statut))
                holder.tvStatut.backgroundTintList = ContextCompat.getColorStateList(context, R.color.vert_fond)
            }
            StatutCandidature.REFUSEE -> {
                holder.tvStatut.setText(R.string.statut_candidature_refusee)
                holder.tvStatut.setTextColor(ContextCompat.getColor(context, R.color.rouge_statut))
                holder.tvStatut.backgroundTintList = ContextCompat.getColorStateList(context, R.color.rouge_fond)
            }
        }
        holder.itemView.setOnClickListener { onClick(candidature) }
    }

    override fun getItemCount(): Int = candidatures.size

    fun mettreAJour(nouvellesCandidatures: List<Candidature>) {
        candidatures = nouvellesCandidatures
        notifyDataSetChanged()
    }
}