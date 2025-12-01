package com.example.friendsurvey

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.friendsurvey.databinding.FragmentStartBinding // Важно: этот импорт может быть красным до первой успешной сборки

/**
 * Стартовый фрагмент, который предлагает пользователю начать опрос.
 */
class StartFragment : Fragment() {

    // Переменная для View Binding. Позволяет безопасно обращаться к элементам макета.
    private var _binding: FragmentStartBinding? = null
    // Эта переменная доступна только между onCreateView и onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // "Надуваем" (создаем) макет для этого фрагмента с помощью View Binding
        _binding = FragmentStartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Здесь мы можем безопасно работать с элементами макета, например, добавить слушатель нажатий
        binding.buttonStart.setOnClickListener {
            // TODO: Добавить сюда навигацию к следующему экрану (фрагменту с вопросом)
            // findNavController().navigate(R.id.action_startFragment_to_questionFragment)
        }
    }

    /**
     * Этот метод вызывается, когда View фрагмента уничтожается.
     * Важно очистить ссылку на binding, чтобы избежать утечек памяти.
     */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
