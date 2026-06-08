package com.nerdworks.negativechessfree;

import android.content.Context;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import appinventor.ai_ketanh.NegativeChessFree.R;

public class Animator {

	Animation animTranslateFromTop;
	Animation animTranslateFromLeft;
	Animation animTranslateFromRight;
	Animation animTranslateFromBottom;
	Animation animTranslateToTop;
	Animation animTranslateToLeft;
	Animation animTranslateToRight;
	Animation animTranslateToBottom;
	
	public Animator(Context context) {
		
		animTranslateFromTop = AnimationUtils.loadAnimation(context, R.anim.anim_translate_from_top);
		animTranslateFromLeft = AnimationUtils.loadAnimation(context, R.anim.anim_translate_from_left);
		animTranslateFromRight = AnimationUtils.loadAnimation(context, R.anim.anim_translate_from_right);
		animTranslateFromBottom = AnimationUtils.loadAnimation(context, R.anim.anim_translate_from_bottom);
		animTranslateToTop = AnimationUtils.loadAnimation(context, R.anim.anim_translate_to_top);
		animTranslateToLeft = AnimationUtils.loadAnimation(context, R.anim.anim_translate_to_left);
		animTranslateToRight = AnimationUtils.loadAnimation(context, R.anim.anim_translate_to_right);
		animTranslateToBottom = AnimationUtils.loadAnimation(context, R.anim.anim_translate_to_bottom);
		
	}

	public void setAllStartOffset(int startOffset) {
		animTranslateFromTop.setStartOffset(startOffset);
		animTranslateFromLeft.setStartOffset(startOffset);
		animTranslateFromRight.setStartOffset(startOffset);
		animTranslateFromBottom.setStartOffset(startOffset);
		animTranslateToTop.setStartOffset(startOffset);
		animTranslateToLeft.setStartOffset(startOffset);
		animTranslateToRight.setStartOffset(startOffset);
		animTranslateToBottom.setStartOffset(startOffset);
	}

}
