package com.example.docsheba.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.docsheba.core.network.RetrofitClient
import com.example.docsheba.core.session.SessionManager
import com.example.docsheba.data.model.DoctorDto
import com.example.docsheba.data.repository.DoctorRepository
import com.example.docsheba.databinding.FragmentSymptomSelectorBinding
import com.example.docsheba.ui.auth.SignInActivity
import com.example.docsheba.ui.booking.BookAppointmentActivity
import kotlinx.coroutines.launch

class SymptomSelectorFragment : Fragment() {
    private var _binding: FragmentSymptomSelectorBinding? = null
    private val binding get() = _binding!!

    private var allDoctors: List<DoctorDto> = emptyList()
    private var gender = "male"
    private var selectedPart = "chest"

    private val partTerms = mapOf(
        "head" to listOf("neurolog", "brain", "ophthalm", "eye", "ent", "ear", "nose", "throat", "dent", "psychiatr"),
        "chest" to listOf("cardio", "heart", "respir", "pulmon", "lung", "thoracic"),
        "abdomen" to listOf("gastro", "digest", "hepat", "liver", "nephro", "kidney", "urolog", "surgery"),
        "pelvis" to listOf("gyne", "obstet", "uro", "pelvic"),
        "arms" to listOf("orthop", "bone", "joint", "rheumat", "rehab"),
        "legs" to listOf("orthop", "bone", "joint", "vascular", "rehab")
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSymptomSelectorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnMale.setOnClickListener {
            gender = "male"
            if (selectedPart == "pelvis") selectedPart = "chest"
            updateRegionUi()
        }
        binding.btnFemale.setOnClickListener {
            gender = "female"
            updateRegionUi()
        }

        val parts = listOf("head", "chest", "abdomen", "pelvis", "arms", "legs")
        val buttons = listOf(
            binding.btnHead, binding.btnChest, binding.btnAbdomen,
            binding.btnPelvis, binding.btnArms, binding.btnLegs
        )
        parts.zip(buttons).forEach { (part, btn) ->
            btn.setOnClickListener {
                selectedPart = part
                updateRegionUi()
            }
        }

        loadDoctors()
    }

    private fun loadDoctors() {
        val repo = DoctorRepository(RetrofitClient.getApi(requireContext()))
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                allDoctors = repo.fetchDoctors()
                updateRegionUi()
            } catch (_: Exception) {
                Toast.makeText(requireContext(), "Failed to load doctors", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateRegionUi() {
        val terms = partTerms[selectedPart].orEmpty()
        val matching = allDoctors.filter { doc ->
            val dept = doc.resolvedDept.lowercase()
            terms.any { dept.contains(it) }
        }
        val departments = matching.map { it.resolvedDept }.filter { it.isNotBlank() }.distinct()

        binding.tvStatus.text = "${gender.uppercase()} • ${selectedPart.uppercase()}"
        binding.lvDepartments.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            if (departments.isEmpty()) listOf("General Medicine") else departments
        )
        binding.lvDepartments.setOnItemClickListener { _, _, pos, _ ->
            val dept = departments.getOrNull(pos)
            val filtered = if (dept == null) matching else matching.filter { it.resolvedDept.equals(dept, true) }
            showDoctors(filtered)
        }
        showDoctors(matching)
    }

    private fun showDoctors(list: List<DoctorDto>) {
        val labels = list.map { "${it.name} (${it.resolvedDept}) - ৳${it.chamberFee ?: "N/A"}" }
        binding.lvDoctors.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, labels)
        binding.lvDoctors.setOnItemClickListener { _, _, pos, _ ->
            val doc = list.getOrNull(pos) ?: return@setOnItemClickListener
            val session = SessionManager(requireContext())
            val targetIntent = Intent(requireContext(), BookAppointmentActivity::class.java)
                .putExtra("doctor_id", doc.resolvedId)
                .putExtra("doctor_name", doc.name)
                .putExtra("doctor_dept", doc.resolvedDept)
                .putExtra("chamber_fee", doc.chamberFee ?: "0")

            if (session.isLoggedIn()) {
                startActivity(targetIntent)
            } else {
                startActivity(
                    Intent(requireContext(), SignInActivity::class.java)
                        .putExtra("callbackUrl", "/book-appointment?doctor=${doc.resolvedId}")
                )
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}