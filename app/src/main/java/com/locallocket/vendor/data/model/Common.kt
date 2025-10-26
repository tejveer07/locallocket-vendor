package com.locallocket.vendor.data.model

import com.google.gson.annotations.SerializedName

// Paged Response
data class PagedResponse<T>(
    @SerializedName("content")
    val content: List<T>,

    @SerializedName("pageable")
    val pageable: Pageable,

    @SerializedName("last")
    val last: Boolean,

    @SerializedName("totalPages")
    val totalPages: Int,

    @SerializedName("totalElements")
    val totalElements: Long,

    @SerializedName("size")
    val size: Int,

    @SerializedName("number")
    val number: Int,

    @SerializedName("sort")
    val sort: Sort,

    @SerializedName("first")
    val first: Boolean,

    @SerializedName("numberOfElements")
    val numberOfElements: Int,

    @SerializedName("empty")
    val empty: Boolean
)

data class Pageable(
    @SerializedName("pageNumber")
    val pageNumber: Int,

    @SerializedName("pageSize")
    val pageSize: Int,

    @SerializedName("sort")
    val sort: Sort,

    @SerializedName("offset")
    val offset: Long,

    @SerializedName("paged")
    val paged: Boolean,

    @SerializedName("unpaged")
    val unpaged: Boolean
)

data class Sort(
    @SerializedName("empty")
    val empty: Boolean,

    @SerializedName("sorted")
    val sorted: Boolean,

    @SerializedName("unsorted")
    val unsorted: Boolean
)

// API Error Response
data class ErrorResponse(
    @SerializedName("error")
    val error: String?,

    @SerializedName("message")
    val message: String?,

    @SerializedName("status")
    val status: Int?
)
