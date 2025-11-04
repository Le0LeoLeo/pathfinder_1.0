package com.youthcareerguide.feature.resume.data.model

import com.google.gson.annotations.SerializedName

/**
 * 履歷模板配置數據模型
 */
data class ResumeTemplateConfig(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("category")
    val category: String,
    @SerializedName("layout")
    val layout: LayoutConfig,
    @SerializedName("colors")
    val colors: ColorConfig,
    @SerializedName("fonts")
    val fonts: FontConfig,
    @SerializedName("sections")
    val sections: List<SectionConfig>
)

data class LayoutConfig(
    @SerializedName("orientation")
    val orientation: String, // portrait, landscape
    @SerializedName("columns")
    val columns: Int,
    @SerializedName("margins")
    val margins: MarginConfig
)

data class MarginConfig(
    @SerializedName("top")
    val top: Float,
    @SerializedName("bottom")
    val bottom: Float,
    @SerializedName("left")
    val left: Float,
    @SerializedName("right")
    val right: Float
)

data class ColorConfig(
    @SerializedName("primary")
    val primary: String,
    @SerializedName("secondary")
    val secondary: String,
    @SerializedName("accent")
    val accent: String,
    @SerializedName("text")
    val text: String,
    @SerializedName("background")
    val background: String
)

data class FontConfig(
    @SerializedName("header")
    val header: FontStyle,
    @SerializedName("subheader")
    val subheader: FontStyle,
    @SerializedName("body")
    val body: FontStyle
)

data class FontStyle(
    @SerializedName("family")
    val family: String,
    @SerializedName("size")
    val size: Float,
    @SerializedName("weight")
    val weight: String, // normal, bold
    @SerializedName("style")
    val style: String // normal, italic
)

data class SectionConfig(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("order")
    val order: Int,
    @SerializedName("required")
    val required: Boolean,
    @SerializedName("fields")
    val fields: List<FieldConfig>
)

data class FieldConfig(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("type")
    val type: String, // text, multiline, list, date
    @SerializedName("required")
    val required: Boolean,
    @SerializedName("placeholder")
    val placeholder: String?
)
