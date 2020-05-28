package gg.turnip.streamer.network.remote

import gg.turnip.streamer.BuildConfig
import okhttp3.*

class MockInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        if (BuildConfig.DEBUG) {
            val uri = chain.request().url().uri().toString()
            val responseString = when {
                uri.endsWith("starred") -> getListOfGamesJson
                else -> ""
            }

            return chain.proceed(chain.request())
                .newBuilder()
                .code(200)
                .protocol(Protocol.HTTP_2)
                .message(responseString)
                .body(
                    ResponseBody.create(
                        MediaType.parse("application/json"),
                        responseString.toByteArray()
                    )
                )
                .addHeader("content-type", "application/json")
                .build()
        } else {
            //just to be on safe side.
            throw IllegalAccessError(
                "MockInterceptor is only meant for Testing Purposes and " +
                        "bound to be used only with DEBUG mode"
            )
        }
    }

}

const val getListOfGamesJson = """
[{
	"id": 1296269,
	"package_name": "MDEwOlJlcG9zaXRvcnkxMjk2MjY5",
	"name": "Hello-World",
	"img_url": "octocat/Hello-World",
	},{
	"id": 1296269,
	"package_name": "MDEwOlJlcG9zaXRvcnkxMjk2MjY5",
	"name": "Hello-World",
	"img_url": "octocat/Hello-World",
	},{
	"id": 1296269,
	"package_name": "MDEwOlJlcG9zaXRvcnkxMjk2MjY5",
	"name": "Hello-World",
	"img_url": "octocat/Hello-World",
	},{
	"id": 1296269,
	"package_name": "MDEwOlJlcG9zaXRvcnkxMjk2MjY5",
	"name": "Hello-World",
	"img_url": "octocat/Hello-World",
	},{
	"id": 1296269,
	"package_name": "MDEwOlJlcG9zaXRvcnkxMjk2MjY5",
	"name": "Hello-World",
	"img_url": "octocat/Hello-World",
	},{
	"id": 1296269,
	"package_name": "MDEwOlJlcG9zaXRvcnkxMjk2MjY5",
	"name": "Hello-World",
	"img_url": "octocat/Hello-World",
	},{
	"id": 1296269,
	"package_name": "MDEwOlJlcG9zaXRvcnkxMjk2MjY5",
	"name": "Hello-World",
	"img_url": "octocat/Hello-World",
	},{
	"id": 1296269,
	"package_name": "MDEwOlJlcG9zaXRvcnkxMjk2MjY5",
	"name": "Hello-World",
	"img_url": "octocat/Hello-World",
	}]
"""