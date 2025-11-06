package com.example.easyfood.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.easyfood.R
import com.example.easyfood.data.db.MealsDatabase
import com.example.easyfood.data.pojo.MealDB
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditRecipeFragment : Fragment(R.layout.fragment_add_recipe) {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_recipe, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val name = view.findViewById<EditText>(R.id.input_name)
        val category = view.findViewById<EditText>(R.id.input_category)
        val country = view.findViewById<EditText>(R.id.input_country)
        val instructions = view.findViewById<EditText>(R.id.input_instructions)
        val thumb = view.findViewById<EditText>(R.id.input_thumb)
        val youtube = view.findViewById<EditText>(R.id.input_youtube)
        val button = view.findViewById<Button>(R.id.button_add)
        button.text = getString(R.string.save_label)

        val mealId = requireArguments().getInt(ARG_MEAL_ID)
        val dao = MealsDatabase.getInstance(requireContext()).dao()

        viewLifecycleOwner.lifecycleScope.launch {
            val meal = withContext(Dispatchers.IO) { dao.getMealById(mealId.toString()) }
            name.setText(meal.mealName)
            category.setText(meal.mealCategory)
            country.setText(meal.mealCountry)
            instructions.setText(meal.mealInstruction)
            thumb.setText(meal.mealThumb)
            youtube.setText(meal.mealYoutubeLink)
        }

        button.setOnClickListener {
            val updated = MealDB(
                mealId = mealId,
                mealName = name.text.toString().trim(),
                mealCountry = country.text.toString().trim(),
                mealCategory = category.text.toString().trim(),
                mealInstruction = instructions.text.toString().trim(),
                mealThumb = thumb.text.toString().trim(),
                mealYoutubeLink = youtube.text.toString().trim()
            )

            if (updated.mealName.isEmpty() || updated.mealCategory.isEmpty()) {
                Toast.makeText(requireContext(), R.string.add_recipe_error_empty, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                withContext(Dispatchers.IO) { dao.updateFavorite(updated) }
                Toast.makeText(requireContext(), R.string.saved_label, Toast.LENGTH_SHORT).show()
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
        }
    }

    companion object {
        const val ARG_MEAL_ID = "arg_meal_id"
    }
}



