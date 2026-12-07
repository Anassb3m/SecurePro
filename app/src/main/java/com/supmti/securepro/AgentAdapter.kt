package com.supmti.securepro

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

// Adaptateur pour afficher la liste des agents dans le RecyclerView
class AgentAdapter(
    private var agents: List<Agent>,
    private val onAgentClick: (Agent) -> Unit
) : RecyclerView.Adapter<AgentAdapter.AgentViewHolder>() {

    companion object {
        // Extrait les 2 initiales de l'agent (ex : Jean Dupont -> JD)
        fun extraireInitiales(prenom: String, nom: String): String {
            val initialePrenom = prenom.trim().firstOrNull()?.uppercaseChar() ?: ""
            val initialeNom = nom.trim().firstOrNull()?.uppercaseChar() ?: ""
            return "$initialePrenom$initialeNom"
        }

        // Applique la couleur du texte et du fond sur le badge de statut
        fun appliquerStyleStatut(badge: TextView, statut: String) {
            val context = badge.context
            badge.text = statut
            when (statut) {
                context.getString(R.string.statut_disponible) -> {
                    badge.setTextColor(ContextCompat.getColor(context, R.color.vert_statut))
                    badge.backgroundTintList = ContextCompat.getColorStateList(context, R.color.vert_fond)
                }
                context.getString(R.string.statut_affecte) -> {
                    badge.setTextColor(ContextCompat.getColor(context, R.color.orange_statut))
                    badge.backgroundTintList = ContextCompat.getColorStateList(context, R.color.orange_fond)
                }
                else -> {
                    badge.setTextColor(ContextCompat.getColor(context, R.color.rouge_statut))
                    badge.backgroundTintList = ContextCompat.getColorStateList(context, R.color.rouge_fond)
                }
            }
        }
    }

    // ViewHolder contenant les vues d'une ligne d'agent
    class AgentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvInitiales: TextView = itemView.findViewById(R.id.tvInitiales)
        val tvNomComplet: TextView = itemView.findViewById(R.id.tvNomComplet)
        val tvSousTitreAgent: TextView = itemView.findViewById(R.id.tvSousTitreAgent)
        val tvSpecialiteVille: TextView = itemView.findViewById(R.id.tvSpecialiteVille)
        val tvStatutBadge: TextView = itemView.findViewById(R.id.tvStatutBadge)
    }

    // Crée la vue d'une ligne à partir du layout item_agent.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AgentViewHolder {
        val vue = LayoutInflater.from(parent.context).inflate(R.layout.item_agent, parent, false)
        return AgentViewHolder(vue)
    }

    // Remplit les données d'un agent dans la ligne correspondante
    override fun onBindViewHolder(holder: AgentViewHolder, position: Int) {
        val agent = agents[position]
        val context = holder.itemView.context

        holder.tvInitiales.text = extraireInitiales(agent.prenom, agent.nom)
        holder.tvNomComplet.text = "${agent.prenom} ${agent.nom}"
        holder.tvSousTitreAgent.text = context.getString(R.string.agent_ligne_sous_titre, agent.matricule)
        holder.tvSpecialiteVille.text = "${agent.specialite} • ${agent.ville}"
        appliquerStyleStatut(holder.tvStatutBadge, agent.statut)

        holder.itemView.setOnClickListener {
            onAgentClick(agent)
        }
    }

    // Retourne le nombre total d'agents affichés
    override fun getItemCount(): Int {
        return agents.size
    }

    // Met à jour la liste affichée après une recherche ou un ajout
    fun mettreAJour(nouvelleListe: List<Agent>) {
        agents = nouvelleListe
        notifyDataSetChanged()
    }
}
