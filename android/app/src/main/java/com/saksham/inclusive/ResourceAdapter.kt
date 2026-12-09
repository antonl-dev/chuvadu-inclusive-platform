package com.saksham.inclusive

import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class ResourceAdapter(
    private val onListen: (ResourceItem) -> Unit,
    private val onToggleSave: (ResourceItem) -> Unit,
    private val onCall: (String) -> Unit,
    private val onOpenUrl: (String) -> Unit
) : RecyclerView.Adapter<ResourceAdapter.ViewHolder>() {

    private var items: List<ResourceItem> = emptyList()
    private var savedIds: Set<String> = emptySet()
    private var highContrast: Boolean = false
    private var simpleView: Boolean = false
    private var fontScale: Float = 1.0f

    fun update(
        newItems: List<ResourceItem>,
        savedIds: Set<String>,
        highContrast: Boolean,
        simpleView: Boolean,
        fontScale: Float
    ) {
        this.items = newItems
        this.savedIds = savedIds
        this.highContrast = highContrast
        this.simpleView = simpleView
        this.fontScale = fontScale
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_resource, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val ctx = holder.itemView.context
        val isSaved = item.id in savedIds

        holder.title.text = item.title
        holder.org.text = item.organisation
        holder.summary.text = item.summary

        holder.title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f * fontScale)
        holder.org.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f * fontScale)
        holder.summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f * fontScale)
        holder.meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f * fontScale)

        if (simpleView) {
            holder.meta.visibility = View.GONE
        } else {
            holder.meta.visibility = View.VISIBLE
            val elig = ctx.getString(R.string.eligibility_label, item.eligibility)
            val loc = ctx.getString(R.string.location_label, item.location)
            holder.meta.text = "$elig\n$loc"
        }

        val bg = ContextCompat.getColor(ctx, if (highContrast) R.color.hc_surface else R.color.surface_default)
        val fg = ContextCompat.getColor(ctx, if (highContrast) R.color.hc_text else R.color.text_default)
        val muted = ContextCompat.getColor(ctx, if (highContrast) R.color.hc_accent else R.color.text_muted)

        holder.cardRoot.setBackgroundColor(bg)
        holder.title.setTextColor(fg)
        holder.summary.setTextColor(fg)
        holder.org.setTextColor(muted)
        holder.meta.setTextColor(muted)

        holder.btnSave.text = ctx.getString(if (isSaved) R.string.saved_card else R.string.save_card)
        holder.btnListen.contentDescription = "${ctx.getString(R.string.listen_card)}: ${item.title}"

        holder.btnListen.setOnClickListener { onListen(item) }
        holder.btnSave.setOnClickListener { onToggleSave(item) }

        if (item.phone.isNotEmpty()) {
            holder.btnCall.visibility = View.VISIBLE
            holder.btnCall.setOnClickListener { onCall(item.phone) }
        } else {
            holder.btnCall.visibility = View.GONE
        }

        if (item.url.isNotEmpty()) {
            holder.btnOpen.visibility = View.VISIBLE
            holder.btnOpen.setOnClickListener { onOpenUrl(item.url) }
        } else {
            holder.btnOpen.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardRoot: LinearLayout = view.findViewById(R.id.card_root)
        val title: TextView = view.findViewById(R.id.tv_title)
        val org: TextView = view.findViewById(R.id.tv_org)
        val summary: TextView = view.findViewById(R.id.tv_summary)
        val meta: TextView = view.findViewById(R.id.tv_meta)
        val btnListen: Button = view.findViewById(R.id.btn_listen)
        val btnSave: Button = view.findViewById(R.id.btn_save)
        val btnCall: Button = view.findViewById(R.id.btn_call)
        val btnOpen: Button = view.findViewById(R.id.btn_open)
    }
}
