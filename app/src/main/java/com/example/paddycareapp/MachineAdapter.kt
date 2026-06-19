package com.example.paddycareapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class MachineAdapter(private val machineList: List<Machine>) :
    RecyclerView.Adapter<MachineAdapter.MachineViewHolder>() {

    class MachineViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val machineImage: ImageView = view.findViewById(R.id.iv_machine_image)
        val machineName: TextView = view.findViewById(R.id.tv_machine_name)
        val machineType: TextView = view.findViewById(R.id.tv_machine_type)
        val location: TextView = view.findViewById(R.id.tv_location)
        val workingHours: TextView = view.findViewById(R.id.tv_working_hours)
        val fuelType: TextView = view.findViewById(R.id.tv_fuel_type)
        val year: TextView = view.findViewById(R.id.tv_year)
        val condition: TextView = view.findViewById(R.id.tv_condition)
        val price: TextView = view.findViewById(R.id.tv_price)
        val favoriteIcon: ImageView = view.findViewById(R.id.iv_favorite)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MachineViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_machine, parent, false)
        return MachineViewHolder(view)
    }

    override fun onBindViewHolder(holder: MachineViewHolder, position: Int) {
        val machine = machineList[position]
        holder.machineName.text = machine.brand ?: "Unknown Machine"
        holder.machineType.text = machine.type
        holder.location.text = machine.location
        holder.workingHours.text = "${machine.workingHours} Working Hours"
        holder.fuelType.text = machine.fuelType
        holder.year.text = machine.year
        holder.condition.text = machine.condition
        holder.price.text = "Rs. ${machine.hourlyRate} /hr"

        val imageUrl = machine.images?.firstOrNull()
        Glide.with(holder.itemView.context)
            .load(imageUrl)
            .placeholder(R.drawable.heading_logo)
            .into(holder.machineImage)
    }

    override fun getItemCount(): Int = machineList.size
}
