package dev.quietplug.xposed

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

/**
 * Companion settings screen for QuietPlug.
 * Uses LSPosed New XSharedPreferences (xposedsharedprefs=true) so hook toggles
 * update live on the next charging event without recompiling.
 */
class SettingsActivity : Activity() {

    private var prefs: SharedPreferences? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // With xposedsharedprefs=true and module enabled in LSPosed,
        // MODE_WORLD_READABLE is redirected safely by the framework.
        val prefsAvailable = try {
            @Suppress("DEPRECATION")
            prefs = getSharedPreferences(Prefs.NAME, Context.MODE_WORLD_READABLE)
            true
        } catch (_: SecurityException) {
            prefs = null
            false
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0B0E14"))
            setPadding(dp(20), dp(28), dp(20), dp(28))
        }

        val title = TextView(this).apply {
            text = "QuietPlug"
            setTextColor(Color.parseColor("#F8FAFC"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "Android 15 · AOSP charging flash & ripple disabler"
            setTextColor(Color.parseColor("#94A3B8"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setPadding(0, dp(4), 0, dp(16))
        }
        root.addView(subtitle)

        val active = isModuleActive()
        root.addView(buildStatusBanner(active, prefsAvailable))

        addSectionLabel(root, "Animations & Screen Wake")
        val visualCard = buildCard()
        addToggle(
            visualCard,
            "Block wired charging ripple",
            "Stops the expanding ripple from the USB port on plug-in.",
            Prefs.KEY_WIRED_RIPPLE,
            Prefs.DEFAULT_WIRED_RIPPLE,
            prefsAvailable
        )
        addDivider(visualCard)
        addToggle(
            visualCard,
            "Block wireless charging overlay",
            "Hides the concentric rings and percentage popup on Qi pads.",
            Prefs.KEY_WIRELESS_ANIM,
            Prefs.DEFAULT_WIRELESS_ANIM,
            prefsAvailable
        )
        addDivider(visualCard)
        addToggle(
            visualCard,
            "Block screen wake on plug-in",
            "Keeps the display dark when connecting power (PowerManagerService).",
            Prefs.KEY_WAKE_ON_PLUG,
            Prefs.DEFAULT_WAKE_ON_PLUG,
            prefsAvailable
        )
        addDivider(visualCard)
        addToggle(
            visualCard,
            "Block screen wake on unplug",
            "Keeps the display dark when removing the cable or lifting from a pad.",
            Prefs.KEY_WAKE_ON_UNPLUG,
            Prefs.DEFAULT_WAKE_ON_UNPLUG,
            prefsAvailable
        )
        addDivider(visualCard)
        addToggle(
            visualCard,
            "Block ambient / Doze plug pulse",
            "Suppresses charging/docking ambient pulses on the lockscreen.",
            Prefs.KEY_DOZE_PULSE,
            Prefs.DEFAULT_DOZE_PULSE,
            prefsAvailable
        )
        root.addView(visualCard)

        addSectionLabel(root, "Optional Feedback (Kept On By Default)")
        val feedbackCard = buildCard()
        addToggle(
            feedbackCard,
            "Mute charging haptics",
            "Leave off to keep the plug-in vibration buzz while staying dark.",
            Prefs.KEY_CHARGING_VIBRATION,
            Prefs.DEFAULT_CHARGING_VIBRATION,
            prefsAvailable
        )
        addDivider(feedbackCard)
        addToggle(
            feedbackCard,
            "Mute charging chime",
            "Leave off to keep the charging start sound via PowerUI.",
            Prefs.KEY_CHARGING_SOUND,
            Prefs.DEFAULT_CHARGING_SOUND,
            prefsAvailable
        )
        root.addView(feedbackCard)

        addSectionLabel(root, "Diagnostics")
        val diagCard = buildCard()
        addToggle(
            diagCard,
            "Debug logging",
            "Writes hook events to LSPosed logcat for troubleshooting.",
            Prefs.KEY_DEBUG_LOGGING,
            Prefs.DEFAULT_DEBUG_LOGGING,
            prefsAvailable
        )
        root.addView(diagCard)

        val footer = TextView(this).apply {
            text = "SystemUI toggles apply immediately on the next plug-in. First-time activation in LSPosed requires a reboot."
            setTextColor(Color.parseColor("#64748B"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setPadding(dp(4), dp(18), dp(4), dp(8))
        }
        root.addView(footer)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0B0E14"))
            addView(root)
        }
        setContentView(scroll)
    }

    private fun buildStatusBanner(active: Boolean, prefsAvailable: Boolean): View {
        val bgColor = if (active && prefsAvailable) "#11221A" else "#231B10"
        val borderColor = if (active && prefsAvailable) "#1F5135" else "#4C3919"
        val textColor = if (active && prefsAvailable) "#4ADE80" else "#FDE68A"

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedRect(Color.parseColor(bgColor), Color.parseColor(borderColor), 12f)
            setPadding(dp(16), dp(14), dp(16), dp(14))

            val headline = TextView(context).apply {
                text = when {
                    active && prefsAvailable -> "Module active in LSPosed"
                    active && !prefsAvailable -> "Active, but shared prefs unavailable"
                    else -> "Not active yet — enable in LSPosed"
                }
                setTextColor(Color.parseColor(textColor))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            addView(headline)

            val detail = TextView(context).apply {
                text = if (active && prefsAvailable) {
                    "Toggles below save live via XSharedPreferences."
                } else {
                    "Open LSPosed Manager, enable QuietPlug, check SystemUI and System Framework scope, then reboot."
                }
                setTextColor(Color.parseColor("#CBD5E1"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                setPadding(0, dp(4), 0, 0)
            }
            addView(detail)
        }
    }

    private fun addSectionLabel(parent: LinearLayout, text: String) {
        val tv = TextView(this).apply {
            this.text = text
            setTextColor(Color.parseColor("#94A3B8"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setPadding(dp(4), dp(20), dp(4), dp(8))
        }
        parent.addView(tv)
    }

    private fun buildCard(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedRect(Color.parseColor("#12161F"), Color.parseColor("#1F2633"), 14f)
        }
    }

    private fun addDivider(card: LinearLayout) {
        val line = View(this).apply {
            setBackgroundColor(Color.parseColor("#1F2633"))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                1
            )
        }
        card.addView(line)
    }

    private fun addToggle(
        card: LinearLayout,
        title: String,
        desc: String,
        key: String,
        defaultVal: Boolean,
        enabled: Boolean
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(14), dp(14), dp(14))
        }

        val textCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = dp(12)
            }
        }

        textCol.addView(
            TextView(this).apply {
                text = title
                setTextColor(Color.parseColor(if (enabled) "#F1F5F9" else "#64748B"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        )
        textCol.addView(
            TextView(this).apply {
                text = desc
                setTextColor(Color.parseColor("#94A3B8"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                setPadding(0, dp(2), 0, 0)
            }
        )

        val toggle = Switch(this).apply {
            isEnabled = enabled
            isChecked = prefs?.getBoolean(key, defaultVal) ?: defaultVal
            setOnCheckedChangeListener { _, isChecked ->
                prefs?.edit()?.putBoolean(key, isChecked)?.apply()
            }
        }

        row.addView(textCol)
        row.addView(toggle)
        row.setOnClickListener {
            if (enabled) toggle.isChecked = !toggle.isChecked
        }
        card.addView(row)
    }

    private fun roundedRect(fill: Int, stroke: Int, radiusDp: Float): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(radiusDp.toInt()).toFloat()
            setColor(fill)
            setStroke(1, stroke)
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    companion object {
        /**
         * Hooked by MainHook inside this module's own process to return true.
         * Never inline or rename without updating MainHook.kt.
         */
        @JvmStatic
        fun isModuleActive(): Boolean = false
    }
}
