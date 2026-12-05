package app.gfont.andriod.domain.model

data class VariableAxis(
    val tag: String,
    val name: String,
    val minValue: Float,
    val maxValue: Float,
    val defaultValue: Float,
    val currentValue: Float = defaultValue,
    val step: Float = 1.0f
) {
    companion object {
        fun weightAxis(current: Float = 400f) = VariableAxis(
            tag = "wght",
            name = "Weight",
            minValue = 100f,
            maxValue = 900f,
            defaultValue = 400f,
            currentValue = current,
            step = 10f
        )

        fun widthAxis(current: Float = 100f) = VariableAxis(
            tag = "wdth",
            name = "Width",
            minValue = 75f,
            maxValue = 125f,
            defaultValue = 100f,
            currentValue = current,
            step = 5f
        )

        fun slantAxis(current: Float = 0f) = VariableAxis(
            tag = "slnt",
            name = "Slant",
            minValue = -10f,
            maxValue = 0f,
            defaultValue = 0f,
            currentValue = current,
            step = 1f
        )

        fun opticalSizeAxis(current: Float = 14f) = VariableAxis(
            tag = "opsz",
            name = "Optical Size",
            minValue = 8f,
            maxValue = 144f,
            defaultValue = 14f,
            currentValue = current,
            step = 1f
        )
    }
}
