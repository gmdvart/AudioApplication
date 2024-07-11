package com.example.audioapplication.domain.util


sealed class RepoResult<T> {
    data class Error<T>(val message: String? = null, val defaultData: T? = null) : RepoResult<T>()
    data class Success<T>(val data: T) : RepoResult<T>()
}