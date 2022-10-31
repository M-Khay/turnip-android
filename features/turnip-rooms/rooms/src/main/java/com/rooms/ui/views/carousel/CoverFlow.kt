package com.rooms.ui.views.carousel

import androidx.viewpager.widget.ViewPager

class CoverFlow(builder: Builder?) {
    //  public static final float DEFAULT_SCALE_VALUE  = 0.3f;
    //  public static final float DEFAULT_PAGER_MARGIN = 0f;
    //   public static final float DEFAULT_SPACE_SIZE   = 0f;
    private val viewPager: ViewPager?
    private val scaleValue: Float
    private val pagerMargin: Float
    private val spaceSize: Float
    private val rotationY: Float

    init {
        requireNotNull(builder) { "A non-null CoverFlow.Builde must be provided" }
        viewPager = builder.viewPager
        scaleValue = builder.scaleValue
        pagerMargin = builder.pagerMargin
        spaceSize = builder.spaceSize
        rotationY = builder.rotationY
        if (viewPager != null) {
            viewPager.setPageTransformer(
                false,
                CoverTransformer(scaleValue, pagerMargin, spaceSize, rotationY)
            )
        }
    }

    class Builder {
        var viewPager: ViewPager? = null
         var scaleValue = 0f
         var pagerMargin = 0f
         var spaceSize = 0f
         var rotationY = 0f
        fun with(viewPager: ViewPager?): Builder {
            this.viewPager = viewPager
            return this
        }



        fun scale(scaleValue: Float): Builder {
            this.scaleValue = scaleValue
            return this
        }

        fun pagerMargin(pagerMargin: Float): Builder {
            this.pagerMargin = pagerMargin
            return this
        }

        fun spaceSize(spaceSize: Float): Builder {
            this.spaceSize = spaceSize
            return this
        }

        fun rotationY(rotationY: Float): Builder {
            this.rotationY = rotationY
            return this
        }

        fun build(): CoverFlow {
            return CoverFlow(this)
        }
    }
}
