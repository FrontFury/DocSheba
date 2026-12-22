package com.example.docsheba.ui.home

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.docsheba.R
import com.example.docsheba.core.network.RetrofitClient
import com.example.docsheba.core.session.SessionManager
import com.example.docsheba.data.model.DoctorDto
import com.example.docsheba.data.repository.DoctorRepository
import com.example.docsheba.databinding.FragmentSymptomSelectorBinding
import com.example.docsheba.ui.adapters.DepartmentAdapter
import com.example.docsheba.ui.adapters.DoctorAdapter
import com.example.docsheba.ui.auth.SignInActivity
import com.example.docsheba.ui.booking.BookAppointmentActivity
import com.example.docsheba.ui.doctors.DoctorDirectoryActivity
import kotlinx.coroutines.launch

class SymptomSelectorFragment : Fragment() {
    private var _binding: FragmentSymptomSelectorBinding? = null
    private val binding get() = _binding!!

    private var allDoctors: List<DoctorDto> = emptyList()
    private var gender = "male"
    private var selectedPart = "chest"
    private var selectedDept = ""

    private val partTerms = mapOf(
        "head" to listOf("neurolog", "brain", "ophthalm", "eye", "ent", "ear", "nose", "throat", "dent", "oral", "psychiatr", "mental"),
        "chest" to listOf("cardio", "heart", "cardiac", "respir", "pulmon", "lung", "thoracic"),
        "abdomen" to listOf("gastro", "digest", "hepat", "liver", "nephro", "kidney", "urolog", "general surgery"),
        "pelvis" to listOf("gyne", "gynae", "obstet", "reproduct", "uro", "pelvic"),
        "arms" to listOf("orthop", "bone", "joint", "rheumat", "physical medicine", "rehab", "musculoskeletal"),
        "legs" to listOf("orthop", "bone", "joint", "vascular", "physical medicine", "rehab", "musculoskeletal")
    )

    private val regOrgans = mapOf(
        "head" to listOf("Eye", "Nose", "Brain", "Ear", "Teeth"),
        "chest" to listOf("Heart", "Lungs"),
        "abdomen" to listOf("Liver", "Spine", "Kidneys", "Stomach"),
        "pelvis" to listOf("Lower Back", "Hip"),
        "arms" to listOf("Arm", "Elbow"),
        "legs" to listOf("Thigh", "Knee", "Ankle", "Foot"),
        "skin" to listOf("Skin")
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSymptomSelectorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.lvDepartments.layoutManager = LinearLayoutManager(requireContext())
        binding.lvDoctors.layoutManager = LinearLayoutManager(requireContext())

        binding.bodyMapView.onPartSelectedListener = { part ->
            handlePartSelect(part)
        }

        binding.btnMale.setOnClickListener {
            handleGenderChange("male")
        }
        binding.btnFemale.setOnClickListener {
            handleGenderChange("female")
        }

        binding.btnSeeAll.setOnClickListener {
            startActivity(Intent(requireContext(), DoctorDirectoryActivity::class.java))
        }

        val parts = listOf("head", "chest", "abdomen", "pelvis", "arms", "legs")
        val buttons = listOf(
            binding.btnHead, binding.btnChest, binding.btnAbdomen,
            binding.btnPelvis, binding.btnArms, binding.btnLegs
        )
        parts.zip(buttons).forEach { (part, btn) ->
            btn.setOnClickListener {
                handlePartSelect(part)
            }
        }

        updateGenderToggleState()
        updatePartButtonsState()
        loadDoctors()
    }

    private fun handlePartSelect(partId: String) {
        var mappedPart = partId
        if (listOf("elbow", "arm").contains(partId)) mappedPart = "arms"
        if (listOf("thigh", "knee", "foot").contains(partId)) mappedPart = "legs"
        if (partId == "neck") mappedPart = "head"

        selectedPart = mappedPart
        selectedDept = ""
        binding.bodyMapView.selectedPart = mappedPart
        updatePartButtonsState()
        updateRegionUi()
    }

    private fun handleGenderChange(newGender: String) {
        gender = newGender
        binding.bodyMapView.gender = newGender
        if (newGender == "male" && selectedPart == "pelvis") {
            handlePartSelect("chest")
        } else {
            handlePartSelect(selectedPart)
        }
        updateGenderToggleState()
    }

    private fun updateGenderToggleState() {
        val primaryColor = ContextCompat.getColor(requireContext(), R.color.doc_primary)
        val mutedTextColor = ContextCompat.getColor(requireContext(), R.color.doc_text_muted_light)

        if (gender == "male") {
            binding.btnMale.backgroundTintList = ColorStateList.valueOf(primaryColor)
            binding.btnMale.setTextColor(Color.WHITE)
            binding.btnFemale.backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
            binding.btnFemale.setTextColor(mutedTextColor)

            binding.tvModelTagBadge.text = "MALE MODEL"
        } else {
            binding.btnFemale.backgroundTintList = ColorStateList.valueOf(primaryColor)
            binding.btnFemale.setTextColor(Color.WHITE)
            binding.btnMale.backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
            binding.btnMale.setTextColor(mutedTextColor)

            binding.tvModelTagBadge.text = "FEMALE MODEL"
        }
    }

    private fun updatePartButtonsState() {
        val primaryColor = ContextCompat.getColor(requireContext(), R.color.doc_primary)
        val parts = listOf("head", "chest", "abdomen", "pelvis", "arms", "legs")
        val buttons = listOf(
            binding.btnHead, binding.btnChest, binding.btnAbdomen,
            binding.btnPelvis, binding.btnArms, binding.btnLegs
        )

        parts.zip(buttons).forEach { (part, btn) ->
            if (part == selectedPart) {
                btn.backgroundTintList = ColorStateList.valueOf(primaryColor)
                btn.setTextColor(Color.WHITE)
                btn.strokeWidth = 0
            } else {
                btn.backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
                btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.doc_text_light))
                btn.strokeWidth = 2
            }
        }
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
        val organs = regOrgans[selectedPart] ?: listOf(selectedPart.replaceFirstChar { it.uppercase() })
        val organText = organs.joinToString(", ")
        binding.tvSelectedOrganBadge.text = "● Selected: $organText"

        val terms = partTerms[selectedPart].orEmpty()
        val matchingDoctors = allDoctors.filter { doc ->
            val dept = doc.resolvedDept.lowercase()
            terms.any { dept.contains(it) }
        }
        val departments = matchingDoctors.map { it.resolvedDept }.filter { it.isNotBlank() }.distinct()
        val deptList = if (departments.isEmpty()) listOf("General Medicine") else departments

        if (selectedDept.isBlank() || !deptList.contains(selectedDept)) {
            selectedDept = deptList.firstOrNull().orEmpty()
        }

        binding.lvDepartments.adapter = DepartmentAdapter(deptList) { deptName ->
            selectedDept = deptName
            filterAndDisplayDoctors(matchingDoctors)
        }

        filterAndDisplayDoctors(matchingDoctors)
    }

    private fun filterAndDisplayDoctors(matchingDoctors: List<DoctorDto>) {
        val filtered = if (selectedDept.isBlank()) {
            matchingDoctors
        } else {
            matchingDoctors.filter { it.resolvedDept.equals(selectedDept, ignoreCase = true) }
        }

        val displayList = if (filtered.isEmpty()) {
            if (matchingDoctors.isEmpty()) allDoctors.take(4) else matchingDoctors
        } else {
            filtered
        }

        showDoctors(displayList)
    }

    private fun showDoctors(list: List<DoctorDto>) {
        binding.lvDoctors.adapter = DoctorAdapter(list) { doc ->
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