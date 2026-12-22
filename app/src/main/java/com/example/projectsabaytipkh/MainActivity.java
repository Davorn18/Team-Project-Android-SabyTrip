package com.example.projectsabaytipkh;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    private static final int MAX_APPENDED_CARDS = 10;
    private int feedPoolIndex = 0;
    private int appendedCount = 0;
    private boolean isAppendingFeed = false;

    private static final class FeedItem {
        final String displayTitle;
        final String title;
        final String province;
        final String summary;
        final int imageRes;
        final String history;
        final String culture;
        final String activities;

        FeedItem(String displayTitle, String title, String province, String summary, int imageRes,
                 String history, String culture, String activities) {
            this.displayTitle = displayTitle;
            this.title = title;
            this.province = province;
            this.summary = summary;
            this.imageRes = imageRes;
            this.history = history;
            this.culture = culture;
            this.activities = activities;
        }
    }

    private final FeedItem[] feedPool = {
            new FeedItem(
                    "Bayon Temple • Siem Reap",
                    "Bayon Temple",
                    "Siem Reap Province",
                    "Built under King Jayavarman VII with over 200 serene smiling stone faces and carvings of daily Khmer life.",
                    R.drawable.bayon_temple,
                    "Standing at the heart of Angkor Thom, Bayon Temple was built by King Jayavarman VII and is famous for over 200 serene smiling stone faces.",
                    "Blending Mahayana Buddhism with classical Khmer craftsmanship, Bayon connects spiritual serenity with living stories of ancient society.",
                    "• Walk through the serene stone towers in morning light\n• Spot everyday Khmer scenes carved along the galleries\n• Capture timeless architectural views"
            ),
            new FeedItem(
                    "Bokor Mountain • Kampot",
                    "Bokor Mountain",
                    "Kampot Province",
                    "Misty highland retreat known for cool mountain air, sweeping views, and layered heritage landmarks.",
                    R.drawable.bokor_mountain,
                    "Rising above southern Cambodia's coastline, Bokor Mountain offers cool mountain air, drifting mist, and historic stone landmarks.",
                    "Set within Preah Monivong National Park, Bokor reflects a mix of highland nature, coastal breezes, and layered regional history.",
                    "• Drive up the winding mountain road in cool air\n• Watch mist drift across viewpoints and trails\n• Explore peaceful pagodas and scenic overlooks"
            ),
            new FeedItem(
                    "Knong Psar • Kampong Speu",
                    "Knong Psar",
                    "Kampong Speu Province",
                    "High grassy meadow inside the Cardamom wilderness with wide horizons, hiking trails, and starlit nights.",
                    R.drawable.knong_psar,
                    "Tucked deep inside the Cardamom wilderness where three provinces meet, Knong Psar is a breathtaking high grassy meadow above the clouds.",
                    "Rooted in community eco-tourism and respect for mountain ecosystems, Knong Psar celebrates mindful travel in untouched nature.",
                    "• Camp under star-filled highland skies\n• Hike scenic ridge trails and watch sunrise\n• Connect with local guides and nature explorers"
            ),
            new FeedItem(
                    "Kirirom Mountain • Kampong Speu",
                    "Kirirom Mountain",
                    "Kampong Speu Province",
                    "Peaceful pine-covered national park offering cool forest breezes, scenic viewpoints, and calm weekend escapes.",
                    R.drawable.kirirom_mountain,
                    "Meaning 'Happy Mountain', Kirirom is Cambodia's first officially designated national park famous for tall pine forests and waterfalls.",
                    "Surrounded by cool pine groves and forest trails, Kirirom is a favorite weekend retreat for families and travelers seeking calm nature.",
                    "• Stroll beneath tall pine trees in fresh air\n• Visit forest viewpoints and nearby waterfalls\n• Enjoy a relaxing weekend retreat in nature"
            ),
            new FeedItem(
                    "Phnom Chisor • Takeo Province",
                    "Phnom Chisor",
                    "Takeo Province",
                    "11th-century Angkorian hilltop brick and sandstone sanctuary overlooking Takeo's countryside and living traditions.",
                    R.drawable.phnom_chisor,
                    "Perched atop a scenic hill in Takeo Province, Phnom Chisor was built in the 11th century during King Suryavarman I's reign.",
                    "Combining ancient Angkorian architecture with active pagoda traditions and Takeo's cultural heritage, Phnom Chisor offers both history and wide views.",
                    "• Climb the stone steps to the hilltop sanctuary\n• Admire ancient doorways and Takeo rice plains\n• Experience local heritage and countryside views"
            ),
            new FeedItem(
                    "Kampong Phluk • Siem Reap",
                    "Kampong Phluk",
                    "Siem Reap Province",
                    "Floating stilt-house community along Tonle Sap Lake surrounded by serene flooded forests.",
                    R.drawable.kampong_phluk,
                    "Built on tall stilts above the seasonal waters of Tonle Sap Lake, Kampong Phluk showcases a remarkable way of life shaped by lake waters.",
                    "Stilt-house villages, fishing traditions, and flooded forests reflect how local Khmer communities live in harmony with the lake.",
                    "• Take a boat ride through stilt villages and flooded forests\n• Observe daily life along Tonle Sap Lake\n• Enjoy sunset over calm waters"
            )
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupAllClicks();

        ScrollView scrollView = findViewById(R.id.mainScrollView);
        LinearLayout feedContainer = findViewById(R.id.feedListContainer);
        TextView tvFooter = findViewById(R.id.tvFeedFooter);
        setupEndlessFeed(scrollView, feedContainer, tvFooter);
    }

    private void openPlaceDetail(String title, String province, int imageRes,
                                 String history, String culture, String activities) {
        Intent intent = new Intent(MainActivity.this, PlaceDetailActivity.class);
        intent.putExtra(PlaceDetailActivity.EXTRA_TITLE, title);
        intent.putExtra(PlaceDetailActivity.EXTRA_PROVINCE, province);
        intent.putExtra(PlaceDetailActivity.EXTRA_IMAGE_RES, imageRes);
        intent.putExtra(PlaceDetailActivity.EXTRA_HISTORY, history);
        intent.putExtra(PlaceDetailActivity.EXTRA_CULTURE, culture);
        intent.putExtra(PlaceDetailActivity.EXTRA_ACTIVITIES, activities);
        startActivity(intent);
    }

    private void setupAllClicks() {
        View btnExploreNow = findViewById(R.id.btnExploreNow);
        if (btnExploreNow != null) {
            btnExploreNow.setOnClickListener(v -> openPlaceDetail(
                    "Bayon Temple",
                    "Siem Reap Province",
                    R.drawable.bayon_temple,
                    "Built in the late 12th to early 13th century under King Jayavarman VII at the center of Angkor Thom, Bayon is famous for over 200 serene smiling stone faces.",
                    "Blending Mahayana Buddhism with royal Khmer heritage, Bayon's bas-reliefs capture everyday life, river markets, and celebrations of ancient Cambodia.",
                    "• Walk through the serene stone towers in morning light\n• Spot everyday Khmer scenes carved along the galleries\n• Capture timeless architectural views"
            ));
        }

        View cardBousra = findViewById(R.id.cardBousra);
        if (cardBousra != null) {
            cardBousra.setOnClickListener(v -> openPlaceDetail(
                    "Bousra Waterfall",
                    "Mondulkiri Province",
                    R.drawable.gem_bousra,
                    "Nestled within lush forest in Mondulkiri Province, Bousra Waterfall is one of Cambodia's most famous natural waterfalls with cascading tiers and refreshing highland air.",
                    "Surrounded by forest landscapes linked to Bunong indigenous heritage and nature conservation, it offers a peaceful connection with Cambodia's eastern highlands.",
                    "• Enjoy the cool mist and scenic waterfall views\n• Walk shaded forest trails and take photos\n• Taste local Mondulkiri coffee and regional dishes"
            ));
        }

        View cardKohTaKiev = findViewById(R.id.cardKohTaKiev);
        if (cardKohTaKiev != null) {
            cardKohTaKiev.setOnClickListener(v -> openPlaceDetail(
                    "Koh Ta Kiev Island",
                    "Preah Sihanouk Province",
                    R.drawable.gem_koh_ta_kiev,
                    "Quiet and uncrowded off Cambodia's southern coast, Koh Ta Kiev features clear turquoise waters, sandy coves, and a relaxed island rhythm.",
                    "Simple eco-conscious stays and coastal traditions encourage slow travel and caring for Cambodia's marine environment.",
                    "• Relax along quiet beaches and swim in clear water\n• Watch sunset along the coastline\n• Unwind away from busy crowds"
            ));
        }

        View cardKampongPhluk = findViewById(R.id.cardKampongPhluk);
        if (cardKampongPhluk != null) {
            cardKampongPhluk.setOnClickListener(v -> openPlaceDetail(
                    "Kampong Phluk",
                    "Siem Reap Province",
                    R.drawable.kampong_phluk,
                    "Built on tall stilts above the seasonal waters of Tonle Sap Lake, Kampong Phluk showcases a remarkable way of life shaped by rising and falling lake waters.",
                    "Stilt-house villages, fishing traditions, and flooded forests reflect how local Khmer communities live in harmony with the lake.",
                    "• Take a boat ride through stilt villages and flooded forests\n• Observe daily life along Tonle Sap Lake\n• Enjoy sunset over calm waters"
            ));
        }

        View catNature = findViewById(R.id.catNature);
        if (catNature != null) {
            catNature.setOnClickListener(v -> openPlaceDetail(
                    "Knong Psar",
                    "Kampong Speu Province",
                    R.drawable.knong_psar,
                    "High inside the Cardamom wilderness, Knong Psar is a wide grassy meadow surrounded by layered mountain ridges and clear skies above the clouds.",
                    "Guided by local community eco-tourism and forest protection, Knong Psar offers an authentic outdoor experience in untouched nature.",
                    "• Camp under starlit highland skies\n• Hike scenic ridge trails and watch sunrise\n• Travel responsibly with local guides"
            ));
        }

        View catBeaches = findViewById(R.id.catBeaches);
        if (catBeaches != null) {
            catBeaches.setOnClickListener(v -> openPlaceDetail(
                    "Koh Ta Kiev Island",
                    "Preah Sihanouk Province",
                    R.drawable.gem_koh_ta_kiev,
                    "Quiet and uncrowded off Cambodia's southern coast, Koh Ta Kiev offers clear turquoise water, sandy coves, and a calm island pace.",
                    "Coastal traditions and eco-friendly stays invite travelers to slow down and enjoy peaceful island shores.",
                    "• Swim in clear coastal waters and relax on sand\n• Enjoy quiet island paths and sea breezes\n• Watch golden sunsets by the shore"
            ));
        }

        View catTemples = findViewById(R.id.catTemples);
        if (catTemples != null) {
            catTemples.setOnClickListener(v -> openPlaceDetail(
                    "Bayon Temple",
                    "Siem Reap Province",
                    R.drawable.bayon_temple,
                    "Built in the late 12th to early 13th century under King Jayavarman VII at the heart of Angkor Thom, Bayon features over 200 serene smiling stone faces.",
                    "Combining Mahayana Buddhist symbolism with Khmer artistry, its carvings tell stories of ancient life, devotion, and empire.",
                    "• Explore the smiling stone towers in morning light\n• Discover bas-relief scenes along temple walls\n• Capture quiet architectural details"
            ));
        }

        View catMountains = findViewById(R.id.catMountains);
        if (catMountains != null) {
            catMountains.setOnClickListener(v -> openPlaceDetail(
                    "Bokor Mountain",
                    "Kampot Province",
                    R.drawable.bokor_mountain,
                    "Rising cool and misty above southern Cambodia, Bokor Mountain is known for refreshing highland breezes, sweeping views, and historic stone landmarks.",
                    "Surrounded by national park forests and coastal winds, Bokor blends scenic mountain nature with southern Cambodian heritage.",
                    "• Drive along scenic mountain roads in cool air\n• Visit misty viewpoints and forest trails\n• Enjoy a calm highland escape"
            ));
        }

        View cardBayon = findViewById(R.id.cardBayon);
        if (cardBayon != null) {
            cardBayon.setOnClickListener(v -> openPlaceDetail(
                    feedPool[0].title, feedPool[0].province, feedPool[0].imageRes,
                    feedPool[0].history, feedPool[0].culture, feedPool[0].activities
            ));
        }

        View cardBokor = findViewById(R.id.cardBokor);
        if (cardBokor != null) {
            cardBokor.setOnClickListener(v -> openPlaceDetail(
                    feedPool[1].title, feedPool[1].province, feedPool[1].imageRes,
                    feedPool[1].history, feedPool[1].culture, feedPool[1].activities
            ));
        }

        View cardKnongPsar = findViewById(R.id.cardKnongPsar);
        if (cardKnongPsar != null) {
            cardKnongPsar.setOnClickListener(v -> openPlaceDetail(
                    feedPool[2].title, feedPool[2].province, feedPool[2].imageRes,
                    feedPool[2].history, feedPool[2].culture, feedPool[2].activities
            ));
        }

        View cardKirirom = findViewById(R.id.cardKirirom);
        if (cardKirirom != null) {
            cardKirirom.setOnClickListener(v -> openPlaceDetail(
                    feedPool[3].title, feedPool[3].province, feedPool[3].imageRes,
                    feedPool[3].history, feedPool[3].culture, feedPool[3].activities
            ));
        }

        View cardPhnomChisor = findViewById(R.id.cardPhnomChisor);
        if (cardPhnomChisor != null) {
            cardPhnomChisor.setOnClickListener(v -> openPlaceDetail(
                    feedPool[4].title, feedPool[4].province, feedPool[4].imageRes,
                    feedPool[4].history, feedPool[4].culture, feedPool[4].activities
            ));
        }

        View cardCultureBanner = findViewById(R.id.cardCultureBanner);
        if (cardCultureBanner != null) {
            cardCultureBanner.setOnClickListener(v -> openPlaceDetail(
                    "Cambodian Culture & Heritage",
                    "Phnom Penh & Across Cambodia",
                    R.drawable.royal,
                    "Cambodian culture is shaped by centuries of royal heritage, classical arts, and deep respect for family and community traditions.",
                    "From classical dance and traditional attire to seasonal festivals and artisan crafts, living traditions connect past and present generations.",
                    "• Visit cultural landmarks and heritage sites\n• Learn about traditional arts and customs\n• Support local artisans and cultural stories"
            ));
        }

        View ivBell = findViewById(R.id.ivBell);
        if (ivBell != null) {
            ivBell.setOnClickListener(v ->
                    Toast.makeText(this, "No new notifications", Toast.LENGTH_SHORT).show()
            );
        }

        ScrollView scrollView = findViewById(R.id.mainScrollView);
        View navHome = findViewById(R.id.navHome);
        if (navHome != null) {
            navHome.setOnClickListener(v -> {
                if (scrollView != null) {
                    scrollView.smoothScrollTo(0, 0);
                }
            });
        }

        View navExplore = findViewById(R.id.navExplore);
        if (navExplore != null) {
            navExplore.setOnClickListener(v ->
                    Toast.makeText(this, "Explore destinations across Cambodia", Toast.LENGTH_SHORT).show()
            );
        }

        View navCenterPin = findViewById(R.id.navCenterPin);
        if (navCenterPin != null) {
            navCenterPin.setOnClickListener(v ->
                    Toast.makeText(this, "Featured destinations & pins", Toast.LENGTH_SHORT).show()
            );
        }

        View navSaved = findViewById(R.id.navSaved);
        if (navSaved != null) {
            navSaved.setOnClickListener(v ->
                    Toast.makeText(this, "Saved places", Toast.LENGTH_SHORT).show()
            );
        }

        View navProfile = findViewById(R.id.navProfile);
        if (navProfile != null) {
            navProfile.setOnClickListener(v -> {
                if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                    startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                } else {
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                }
            });
        }
    }

    private void setupEndlessFeed(ScrollView scrollView, LinearLayout feedContainer, TextView tvFooter) {
        if (scrollView == null || feedContainer == null) return;

        scrollView.getViewTreeObserver().addOnScrollChangedListener(() -> {
            if (isAppendingFeed || appendedCount >= MAX_APPENDED_CARDS) return;

            View lastChild = scrollView.getChildAt(0);
            if (lastChild == null) return;

            int diff = lastChild.getBottom() - (scrollView.getHeight() + scrollView.getScrollY());
            if (diff <= 140) {
                isAppendingFeed = true;
                appendNextFeedCard(feedContainer, tvFooter);
                scrollView.postDelayed(() -> isAppendingFeed = false, 350);
            }
        });
    }

    private void appendNextFeedCard(LinearLayout feedContainer, TextView tvFooter) {
        FeedItem item = feedPool[feedPoolIndex % feedPool.length];
        feedPoolIndex++;
        appendedCount++;

        CardView card = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        int marginH = dpToPx(14);
        cardParams.setMargins(marginH, dpToPx(12), marginH, dpToPx(12));
        card.setLayoutParams(cardParams);
        card.setRadius(dpToPx(16));
        card.setCardElevation(dpToPx(3));
        card.setCardBackgroundColor(0xFFFFFFFF);
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> openPlaceDetail(
                item.title, item.province, item.imageRes,
                item.history, item.culture, item.activities
        ));

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        int pad = dpToPx(12);
        inner.setPadding(pad, pad, pad, pad);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(item.displayTitle);
        tvTitle.setTextColor(0xFF123C2F);
        tvTitle.setTextSize(15f);
        tvTitle.setTypeface(tvTitle.getTypeface(), Typeface.BOLD);

        TextView tvDesc = new TextView(this);
        tvDesc.setText(item.summary);
        tvDesc.setTextColor(0xFF333C38);
        tvDesc.setTextSize(12f);
        LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        descParams.topMargin = dpToPx(4);
        tvDesc.setLayoutParams(descParams);

        ImageView iv = new ImageView(this);
        LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(190)
        );
        imgParams.topMargin = dpToPx(10);
        iv.setLayoutParams(imgParams);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setImageResource(item.imageRes);

        inner.addView(tvTitle);
        inner.addView(tvDesc);
        inner.addView(iv);
        card.addView(inner);

        int insertIndex = Math.max(0, feedContainer.getChildCount() - 1);
        feedContainer.addView(card, insertIndex);

        if (tvFooter != null && appendedCount >= MAX_APPENDED_CARDS) {
            tvFooter.setText("You've explored all featured stories");
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}