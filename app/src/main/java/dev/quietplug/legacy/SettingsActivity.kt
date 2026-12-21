package dev.quietplug.legacy

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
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
 * Companion settings screen for QuietPlug Legacy (Android 9 Pie – 11 R).
 * Pure Android SDK widgets for full API 28–30 compatibility.
 * Supports LSPosed (xposedsharedprefs=true) and safely handles older EdXposed builds.
 */
class SettingsActivity : Activity() {

    private var prefs: SharedPreferences? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // LSPosed redirects MODE_WORLD_READABLE automatically when xposedsharedprefs=true.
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
            text = "QuietPlug Legacy"
            setTextColor(Color.parseColor("#F8FAFC"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "Android 9–11 (Pie–R) · API ${Build.VERSION.SDK_INT} detected"
            setTextColor(Color.parseColor("#94A3B8"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setPadding(0, dp(4), 0, dp(16))
        }
        root.addView(subtitle)

        val active = isModuleActive()
        root.addView(buildStatusBanner(active, prefsAvailable))

        addSectionLabel(root, "Screen Wake & Animations (Pie – R)")
        val visualCard = buildCard()
        addToggle(
            visualCard,
            "Block screen wake on plug-in",
            "Keeps the display dark when connecting USB or wireless power (PowerManagerService).",
            Prefs.KEY_WAKE_ON_PLUG,
            Prefs.DEFAULT_WAKE_ON_PLUG,
            prefsAvailable
        )
        addDivider(visualCard)
        addToggle(
            visualCard,
            "Block screen wake on unplug",
            "Keeps the display dark when disconnecting power.",
            Prefs.KEY_WAKE_ON_UNPLUG,
            Prefs.DEFAULT_WAKE_ON_UNPLUG,
            prefsAvailable
        )
        addDivider(visualCard)
        addToggle(
            visualCard,
            "Block wireless charging overlay",
            "Hides WirelessChargingAnimation & StatusBar ring burst (API 28–30).",
            Prefs.KEY_WIRELESS_ANIM,
            Prefs.DEFAULT_WIRELESS_ANIM,
            prefsAvailable
        )
        addDivider(visualCard)
        addToggle(
            visualCard,
            "Block ambient / Doze plug pulse",
            "Suppresses docking/charging pulses in DozeTriggers (2-arg & 3-arg).",
            Prefs.KEY_DOZE_PULSE,
            Prefs.DEFAULT_DOZE_PULSE,
            prefsAvailable
        )
        addDivider(visualCard)
        addToggle(
            visualCard,
            "Block keyguard charging text flash",
            "Hides transient \"Charging\" status flashes on plug-in.",
            Prefs.KEY_KEYGUARD_FLASH,
            Prefs.DEFAULT_KEYGUARD_FLASH,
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
            "Writes hook events to Xposed/LSPosed logcat.",
            Prefs.KEY_DEBUG_LOGGING,
            Prefs.DEFAULT_DEBUG_LOGGING,
            prefsAvailable
        )
        root.addView(diagCard)

        val footer = TextView(this).apply {
            text = "Built specifically for Android 9 Pie, 10 Q, and 11 R (no Android 12 ripple classes needed)."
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

            addView(
                TextView(context).apply {
                    text = when {
                        active && prefsAvailable -> "Module active (live settings ready)"
                        active && !prefsAvailable -> "Active — legacy hooks using compile-time defaults"
                        else -> "Not active yet — enable in LSPosed / EdXposed"
                    }
                    setTextColor(Color.parseColor(textColor))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
            )

            addView(
                TextView(context).apply {
                    text = when {
                        active && prefsAvailable -> "Toggles save live via XSharedPreferences."
                        active && !prefsAvailable -> "Older EdXposed builds do not redirect MODE_WORLD_READABLE; compiled defaults remain active."
                        else -> "Enable QuietPlug Legacy in LSPosed (or EdXposed), select SystemUI and System Framework, then reboot."
                    }
                    setTextColor(Color.parseColor("#CBD5E1"))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                    setPadding(0, dp(4), 0, 0)
                }
            )
        }
    }

    private fun addSectionLabel(parent: LinearLayout, text: String) {
        parent.addView(
            TextView(this).apply {
                this.text = text
                setTextColor(Color.parseColor("#94A3B8"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                setPadding(dp(4), dp(20), dp(4), dp(8))
            }
        )
    }

    private fun buildCard(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedRect(Color.parseColor("#12161F"), Color.parseColor("#1F2633"), 14f)
        }
    }

    private fun addDivider(card: LinearLayout) {
        card.addView(
            View(this).apply {
                setBackgroundColor(Color.parseColor("#1F2633"))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    1
                )
            }
        )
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
        @JvmStatic
        fun isModuleActive(): Boolean = false
    }
}
