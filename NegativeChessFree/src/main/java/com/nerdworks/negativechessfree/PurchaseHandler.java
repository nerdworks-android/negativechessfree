package com.nerdworks.negativechessfree;

import android.app.Activity;
import android.content.Context;

import androidx.annotation.NonNull;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ConsumeParams;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PurchaseHandler {

    public static final String SKU_BUY_COINS_1000  = "buy_coins_1000";
    public static final String SKU_BUY_COINS_5000  = "buy_coins_5000";
    public static final String SKU_BUY_COINS_10000 = "buy_coins_10000";

    private BillingClient billingClient;
    private final Map<String, ProductDetails> productDetailsMap = new HashMap<>();
    public static Context myApplicationContext;

    private final PurchasesUpdatedListener purchasesUpdatedListener = (billingResult, purchases) -> {
        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (Purchase purchase : purchases) {
                consumePurchase(purchase);
            }
        }
    };

    public PurchaseHandler(Context context) {
        myApplicationContext = context;

        billingClient = BillingClient.newBuilder(context)
                .setListener(purchasesUpdatedListener)
                .enablePendingPurchases()
                .build();

        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(@NonNull BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    queryProductDetails();
                    queryExistingPurchases();
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                // Retry is handled on the next purchase attempt
            }
        });
    }

    private void queryProductDetails() {
        List<QueryProductDetailsParams.Product> products = Arrays.asList(
                QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(SKU_BUY_COINS_1000)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build(),
                QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(SKU_BUY_COINS_5000)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build(),
                QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(SKU_BUY_COINS_10000)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
        );

        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(products)
                .build();

        billingClient.queryProductDetailsAsync(params, (billingResult, productDetailsList) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                for (ProductDetails pd : productDetailsList) {
                    productDetailsMap.put(pd.getProductId(), pd);
                }
            }
        });
    }

    private void queryExistingPurchases() {
        billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build(),
                (billingResult, purchases) -> {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                        for (Purchase purchase : purchases) {
                            consumePurchase(purchase);
                        }
                    }
                }
        );
    }

    private void consumePurchase(Purchase purchase) {
        ConsumeParams consumeParams = ConsumeParams.newBuilder()
                .setPurchaseToken(purchase.getPurchaseToken())
                .build();

        billingClient.consumeAsync(consumeParams, (billingResult, purchaseToken) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                String productId = purchase.getProducts().isEmpty() ? "" : purchase.getProducts().get(0);
                switch (productId) {
                    case SKU_BUY_COINS_1000:
                        SharedPreferencesDB.addCoinsInTheBank(myApplicationContext, 1000);
                        break;
                    case SKU_BUY_COINS_5000:
                        SharedPreferencesDB.addCoinsInTheBank(myApplicationContext, 5000);
                        break;
                    case SKU_BUY_COINS_10000:
                        SharedPreferencesDB.addCoinsInTheBank(myApplicationContext, 10000);
                        break;
                }
            }
        });
    }

    public void makePurchase(Activity activity, String productId) {
        ProductDetails productDetails = productDetailsMap.get(productId);
        if (productDetails == null) return;

        List<BillingFlowParams.ProductDetailsParams> productDetailsParamsList = Arrays.asList(
                BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(productDetails)
                        .build()
        );

        BillingFlowParams billingFlowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(productDetailsParamsList)
                .build();

        billingClient.launchBillingFlow(activity, billingFlowParams);
    }

    public String getProductDescription(String productId) {
        ProductDetails pd = productDetailsMap.get(productId);
        if (pd != null) return pd.getDescription();
        switch (productId) {
            case SKU_BUY_COINS_1000:  return "Buy 1,000 Coins";
            case SKU_BUY_COINS_5000:  return "Buy 5,000 Coins";
            case SKU_BUY_COINS_10000: return "Buy 10,000 Coins";
            default: return productId;
        }
    }

    public String getProductPrice(String productId) {
        ProductDetails pd = productDetailsMap.get(productId);
        if (pd != null && pd.getOneTimePurchaseOfferDetails() != null) {
            return pd.getOneTimePurchaseOfferDetails().getFormattedPrice();
        }
        return "";
    }

    public void onDestroy() {
        if (billingClient != null) {
            billingClient.endConnection();
        }
    }
}
