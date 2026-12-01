gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#7C4DFF"))
            }
            elevation = dp(6).toFloat()
        }
        bubbleParams = newParams(size, size).apply { x = dp(16); y = dp(120) }
        makeDraggable(v, bubbleParams, { bubble }) { openPanel() }
        bubble = v
        wm.addView(v, bubbleParams)
    }

    private fun createPanel() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(Color.parseColor("#E6161616"))
            }
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(12), dp(8), dp(12))
        }
        val title = TextView(this).apply {
            text = "fr1zclient"
            textSize = 20f
            setTextColor(Color.WHITE)
        }
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(TextView(this).apply {
            text = "✕"
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setOnClickListener { closePanel() }
        }, LinearLayout.LayoutParams(dp(44), dp(44)))
        root.addView(header)

        root.addView(View(this), LinearLayout.LayoutParams(-1, 0, 1f))

        val menu = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        for (i in 1..4) {
            menu.addView(TextView(this).apply {
                text = "Функция $i"
                textSize = 12f
                setTextColor(Color.parseColor("#BBBBBB"))
                gravity = Gravity.CENTER
                background = GradientDrawable().apply {
                    cornerRadius = dp(10).toFloat()
                    setColor(Color.parseColor("#2A2A2A"))
                }
                setOnClickListener { }
            }, LinearLayout.LayoutParams(0, dp(48), 1f).apply { setMargins(dp(4), 0, dp(4), 0) })
        }
        root.addView(menu)

        panelParams = newParams(dp(300), dp(360)).apply { x = dp(40); y = dp(100) }
        makeDraggable(title, panelParams, { panel }, null)
        panel = root
    }

    private fun openPanel() {
        val p = panel ?: return
        if (p.parent == null) {
            panelParams.x = bubbleParams.x
            panelParams.y = bubbleParams.y
            wm.addView(p, panelParams)
        }
        bubble?.visibility = View.GONE
    }

    private fun closePanel() {
        panel?.takeIf { it.parent != null }?.let { wm.removeView(it) }
        bubble?.visibility = View.VISIBLE
    }

    override fun onDestroy() {
        panel?.takeIf { it.parent != null }?.let { wm.removeView(it) }
        bubble?.let { wm.removeView(it) }
        bubble = null; panel = null
        super.onDestroy()
    }
}
