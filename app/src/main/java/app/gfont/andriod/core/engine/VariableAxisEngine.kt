package app.gfont.andriod.core.engine

import app.gfont.andriod.domain.model.VariableAxis

object VariableAxisEngine {
    fun buildVariationSettingsString(axes: List<VariableAxis>): String {
        return axes.joinToString(separator = ", ") { axis ->
            "'${axis.tag}' ${axis.currentValue}"
        }
    }

    fun parseAvailableAxes(family: String): List<VariableAxis> {
        // Standard variable font axes defaults for variable-capable families
        return listOf(
            VariableAxis(tag = "wght", name = "Weight", minValue = 100f, maxValue = 900f, defaultValue = 400f, currentValue = 400f, step = 10f),
            VariableAxis(tag = "wdth", name = "Width", minValue = 75f, maxValue = 125f, defaultValue = 100f, currentValue = 100f, step = 1f),
            VariableAxis(tag = "slnt", name = "Slant", minValue = -10f, maxValue = 0f, defaultValue = 0f, currentValue = 0f, step = 1f),
            VariableAxis(tag = "opsz", name = "Optical Size", minValue = 6f, maxValue = 72f, defaultValue = 14f, currentValue = 14f, step = 1f)
        )
    }
}
