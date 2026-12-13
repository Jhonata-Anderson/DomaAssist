package com.example.domaassist

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.example.domaassist.dados.Mensagem
import com.example.domaassist.dados.TipoMensagem

/** Adapter da ListView da tela principal. */
class MensagemAdapter(context: Context, itens: List<Mensagem>) :
    ArrayAdapter<Mensagem>(context, 0, itens) {

    var selecionado: Int = -1

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val v = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_mensagem, parent, false)
        val m = getItem(position)!!
        v.findViewById<TextView>(R.id.icone).text = m.tipo.icone
        v.findViewById<TextView>(R.id.titulo).text = m.titulo
        v.findViewById<TextView>(R.id.texto).text = m.texto
        v.findViewById<TextView>(R.id.hora).text = m.hora
        v.setBackgroundResource(
            when {
                m.tipo == TipoMensagem.ALERTA -> R.drawable.bg_item_alerta
                position == selecionado -> R.drawable.bg_item_selecionado
                else -> R.drawable.bg_item
            }
        )
        v.contentDescription = m.paraFala()
        return v
    }
}
