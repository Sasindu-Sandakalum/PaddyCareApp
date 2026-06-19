package com.example.paddycareapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.util.Log
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class MachineFragment : Fragment() {

    private lateinit var rvMachines: RecyclerView
    private lateinit var machineAdapter: MachineAdapter
    private val machineList = mutableListOf<Machine>()
    private lateinit var databaseReference: DatabaseReference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_machine, container, false)

        rvMachines = view.findViewById(R.id.rv_machines)
        rvMachines.layoutManager = LinearLayoutManager(context)
        machineAdapter = MachineAdapter(machineList)
        rvMachines.adapter = machineAdapter

        databaseReference = FirebaseDatabase.getInstance().getReference("Machines")
        fetchMachineData()

        return view
    }

    private fun fetchMachineData() {
        Log.d("MachineFragment", "Fetching data from Firebase...")
        databaseReference.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d("MachineFragment", "Data received. Count: ${snapshot.childrenCount}")
                machineList.clear()
                // Iterate through User IDs
                for (userSnapshot in snapshot.children) {
                    // Iterate through Machine IDs for each user
                    for (machineSnapshot in userSnapshot.children) {
                        val machine = machineSnapshot.getValue(Machine::class.java)
                        Log.d("MachineFragment", "Parsed machine: $machine")
                        machine?.let { machineList.add(it) }
                    }
                }
                machineAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("MachineFragment", "Error loading machines", error.toException())
                Toast.makeText(context, "Failed to load machines: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}