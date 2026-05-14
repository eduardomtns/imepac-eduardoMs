package br.com.faculdade.appandroidstudio.sorveteria.ui.mais;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import br.com.faculdade.appandroidstudio.R;
import br.com.faculdade.appandroidstudio.databinding.FragmentMaisBinding;

public class MaisFragment extends Fragment {

    private FragmentMaisBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMaisBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.cardClientes.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_mais_to_clientes));
        binding.cardEstoque.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_mais_to_estoque));
        binding.cardFinanceiro.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_mais_to_financeiro));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
