package com.github.labpro22.a17.nimons360.ui.family

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView
import com.github.labpro22.a17.nimons360.data.remote.model.FamilyMember
import com.github.labpro22.a17.nimons360.databinding.ItemFamilyMemberBinding

class FamilyMemberAdapter(
    private var members: List<FamilyMember>,
    private val currentUserEmail: String = "" // Detection for "You" badge
) : RecyclerView.Adapter<FamilyMemberAdapter.MemberViewHolder>() {

    init {
        // Sort to always make yourself on top in the members list
        members = members.sortedWith(
            compareByDescending<FamilyMember> { it.email == currentUserEmail }
                .thenBy { it.fullName }
        )
    }

    private val avatarColors = listOf(
        "#1565C0", "#AD1457", "#2E7D32", "#F57F17", "#6A1B9A",
        "#00695C", "#E65100", "#283593", "#558B2F", "#37474F"
    )

    private fun getColorForName(name: String): Int {
        if (name.isEmpty()) return avatarColors[0].toColorInt()
        val hash = name.fold(0) { acc, c -> acc + c.code }
        return avatarColors[hash % avatarColors.size].toColorInt()
    }

    inner class MemberViewHolder(val binding: ItemFamilyMemberBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(member: FamilyMember) {
            binding.tvMemberName.text = member.fullName
            binding.tvMemberEmail.text = member.email

            binding.tvAvatarInitial.text = member.fullName.firstOrNull()?.uppercase() ?: "?"
            binding.cvAvatar.setCardBackgroundColor(getColorForName(member.fullName))

            // Show "You" badge
            if (member.email == currentUserEmail) {
                binding.cvYouBadge.visibility = View.VISIBLE
            } else {
                binding.cvYouBadge.visibility = View.GONE
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemberViewHolder {
        val binding = ItemFamilyMemberBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MemberViewHolder(binding)
    }

    override fun getItemCount(): Int = members.size

    override fun onBindViewHolder(holder: MemberViewHolder, position: Int) {
        holder.bind(members[position])
    }

//    fun updateData(newMembers: List<FamilyMember>) {
//        this.members = newMembers
//        notifyDataSetChanged()
//    }
}