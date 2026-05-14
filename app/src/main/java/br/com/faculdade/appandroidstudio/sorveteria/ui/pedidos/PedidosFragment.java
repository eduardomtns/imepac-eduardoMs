package br.com.faculdade.appandroidstudio.sorveteria.ui.pedidos;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

import br.com.faculdade.appandroidstudio.R;
import br.com.faculdade.appandroidstudio.databinding.FragmentPedidosBinding;
import br.com.faculdade.appandroidstudio.databinding.ItemPedidoCardBinding;
import br.com.faculdade.appandroidstudio.sorveteria.data.SorveteriaRepository;
import br.com.faculdade.appandroidstudio.sorveteria.model.Pedido;
import br.com.faculdade.appandroidstudio.sorveteria.model.StatusPedido;
import br.com.faculdade.appandroidstudio.sorveteria.ui.util.UiUtils;

public class PedidosFragment extends Fragment {

    private FragmentPedidosBinding binding;
    private SorveteriaRepository repo;
    private final PedidosAdapter adapter = new PedidosAdapter();
    private Filtro filtro = Filtro.TODOS;

    private enum Filtro {
        TODOS,
        ANDAMENTO,
        CONCLUIDOS,
        CANCELADOS
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPedidosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = SorveteriaRepository.get();
        binding.recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recycler.setAdapter(adapter);

        montarFiltros();
        recarregar();
    }

    private void montarFiltros() {
        ChipGroup g = binding.chipFiltro;
        g.removeAllViews();
        g.setSingleSelection(true);

        addChip(g, R.string.pedidos_filtro_todos, Filtro.TODOS);
        addChip(g, R.string.pedidos_filtro_andamento, Filtro.ANDAMENTO);
        addChip(g, R.string.pedidos_filtro_concluidos, Filtro.CONCLUIDOS);
        addChip(g, R.string.pedidos_filtro_cancelados, Filtro.CANCELADOS);

        if (g.getChildCount() > 0) {
            View first = g.getChildAt(0);
            g.check(first.getId());
        }

        g.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == View.NO_ID) {
                return;
            }
            Chip c = group.findViewById(checkedId);
            if (c == null || c.getTag() == null) {
                return;
            }
            filtro = (Filtro) c.getTag();
            recarregar();
        });
    }

    private void addChip(ChipGroup group, int titleRes, Filtro tag) {
        Chip chip = new Chip(requireContext());
        chip.setText(titleRes);
        chip.setTag(tag);
        chip.setCheckable(true);
        chip.setId(View.generateViewId());
        group.addView(chip);
    }

    private void recarregar() {
        List<Pedido> base = repo.getPedidos();
        List<Pedido> out = new ArrayList<>();
        for (Pedido p : base) {
            if (passaFiltro(p)) {
                out.add(p);
            }
        }
        adapter.submit(out, this::onAtualizarStatus);
    }

    private boolean passaFiltro(Pedido p) {
        switch (filtro) {
            case ANDAMENTO:
                return p.getStatus() == StatusPedido.EM_ANDAMENTO;
            case CONCLUIDOS:
                return p.getStatus() == StatusPedido.CONCLUIDO;
            case CANCELADOS:
                return p.getStatus() == StatusPedido.CANCELADO;
            default:
                return true;
        }
    }

    private void onAtualizarStatus() {
        recarregar();
    }

    @Override
    public void onResume() {
        super.onResume();
        recarregar();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private interface PedidoListener {
        void changed();
    }

    private static final class PedidosAdapter extends RecyclerView.Adapter<PedidosAdapter.Holder> {

        private final List<Pedido> data = new ArrayList<>();
        private PedidoListener listener;

        void submit(List<Pedido> list, PedidoListener listener) {
            this.listener = listener;
            data.clear();
            data.addAll(list);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater inf = LayoutInflater.from(parent.getContext());
            return new Holder(ItemPedidoCardBinding.inflate(inf, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            Pedido p = data.get(position);
            h.bind(p, listener);
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static final class Holder extends RecyclerView.ViewHolder {
            private final ItemPedidoCardBinding b;

            Holder(ItemPedidoCardBinding b) {
                super(b.getRoot());
                this.b = b;
            }

            void bind(Pedido p, PedidoListener listener) {
                b.textId.setText("Pedido");
                b.textStatus.setText(p.getStatus().getRotulo());
                b.textStatus.setBackgroundResource(R.drawable.sorvet_chip_status_bg);
                int color = colorFor(p.getStatus());
                ViewCompat.setBackgroundTintList(b.textStatus, ColorStateList.valueOf(color));

                int n = p.getItens().size();
                b.textResumo.setText(n + " itens · " + p.getPagamento().getRotulo());
                b.textTotal.setText(UiUtils.formatMoney(p.getTotal()));

                b.btnConcluir.setEnabled(p.getStatus() == StatusPedido.EM_ANDAMENTO);
                b.btnCancelar.setEnabled(p.getStatus() != StatusPedido.CANCELADO);

                b.btnConcluir.setOnClickListener(v -> {
                    SorveteriaRepository.get().atualizarStatusPedido(p.getId(), StatusPedido.CONCLUIDO);
                    if (listener != null) {
                        listener.changed();
                    }
                });
                b.btnCancelar.setOnClickListener(v -> {
                    SorveteriaRepository.get().atualizarStatusPedido(p.getId(), StatusPedido.CANCELADO);
                    if (listener != null) {
                        listener.changed();
                    }
                });
            }

            private static int colorFor(StatusPedido s) {
                if (s == StatusPedido.CONCLUIDO) {
                    return 0xFF16A34A;
                }
                if (s == StatusPedido.CANCELADO) {
                    return 0xFFDC2626;
                }
                return 0xFFEAB308;
            }
        }
    }
}
