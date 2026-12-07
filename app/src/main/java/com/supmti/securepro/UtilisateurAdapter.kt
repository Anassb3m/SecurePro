package com.supmti.securepro

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

// Adaptateur pour afficher les utilisateurs et gérer leurs rôles (Administrateur)
class UtilisateurAdapter(
    private var utilisateurs: List<Utilisateur>,
    private val emailCourant: String,
    private val onChangerRoleClick: (Utilisateur) -> Unit,
    private val onSupprimerClick: (Utilisateur) -> Unit
) : RecyclerView.Adapter<UtilisateurAdapter.UtilisateurViewHolder>() {

    class UtilisateurViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNomUtilisateur: TextView = itemView.findViewById(R.id.tvNomUtilisateur)
        val tvEmailUtilisateur: TextView = itemView.findViewById(R.id.tvEmailUtilisateur)
        val tvRoleUtilisateur: TextView = itemView.findViewById(R.id.tvRoleUtilisateur)
        val btnSupprimerUtilisateur: ImageButton = itemView.findViewById(R.id.btnSupprimerUtilisateur)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UtilisateurViewHolder {
        val vue = LayoutInflater.from(parent.context).inflate(R.layout.item_utilisateur, parent, false)
        return UtilisateurViewHolder(vue)
    }

    override fun onBindViewHolder(holder: UtilisateurViewHolder, position: Int) {
        val utilisateur = utilisateurs[position]
        val context = holder.itemView.context

        holder.tvNomUtilisateur.text = utilisateur.nom
        holder.tvEmailUtilisateur.text = utilisateur.email
        holder.tvRoleUtilisateur.text = utilisateur.role

        // Couleur du badge selon le rôle
        when (utilisateur.role) {
            Permissions.ROLE_ADMIN -> {
                holder.tvRoleUtilisateur.setTextColor(ContextCompat.getColor(context, R.color.bleu_marine))
                holder.tvRoleUtilisateur.backgroundTintList = ContextCompat.getColorStateList(context, R.color.bleu_clair)
            }
            Permissions.ROLE_AGENCE -> {
                holder.tvRoleUtilisateur.setTextColor(ContextCompat.getColor(context, R.color.orange_statut))
                holder.tvRoleUtilisateur.backgroundTintList = ContextCompat.getColorStateList(context, R.color.orange_fond)
            }
            else -> {
                holder.tvRoleUtilisateur.setTextColor(ContextCompat.getColor(context, R.color.vert_statut))
                holder.tvRoleUtilisateur.backgroundTintList = ContextCompat.getColorStateList(context, R.color.vert_fond)
            }
        }

        // L'administrateur connecté ne peut pas modifier ou supprimer son propre compte ici
        val estMoiMeme = utilisateur.email.equals(emailCourant, ignoreCase = true)
        if (estMoiMeme) {
            holder.btnSupprimerUtilisateur.visibility = View.GONE
            holder.itemView.setOnClickListener(null)
        } else {
            holder.btnSupprimerUtilisateur.visibility = View.VISIBLE
            holder.itemView.setOnClickListener { onChangerRoleClick(utilisateur) }
            holder.btnSupprimerUtilisateur.setOnClickListener { onSupprimerClick(utilisateur) }
        }
    }

    override fun getItemCount(): Int {
        return utilisateurs.size
    }

    fun mettreAJour(nouvelleListe: List<Utilisateur>) {
        utilisateurs = nouvelleListe
        notifyDataSetChanged()
    }
}
