const { test, describe, before, after, beforeEach } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require('@firebase/rules-unit-testing');

const PROJECT_ID = 'gen-lang-client-0513498235';
const DATABASE_ID = 'ai-studio-android-sale-8ba94dec-f876-4678-b0f4-51d2e13fb575';

let testEnv;

function validUserProfile(uid, overrides = {}) {
  const now = new Date();
  return {
    userId: uid,
    name: 'Mona Hassan',
    username: 'mona_h',
    address: 'Nasr City, Cairo',
    work: 'Designer',
    phone: '01012345678',
    birthDate: '1996-05-12',
    gender: 'FEMALE',
    email: 'mona@example.com',
    accountRole: 'seller',
    selectedGender: 'FEMALE',
    selectedAreaId: 'nasr_city',
    marketingConsent: false,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validOffer(ownerId, overrides = {}) {
  const now = new Date();
  return {
    ownerId,
    storeName: 'Cairo Home Hub',
    title: 'Air Fryer 5L Deal',
    mainCategoryId: 'appliances',
    subcategoryId: 'air_fryer',
    targetGender: 'UNISEX',
    promoBadge: '25% OFF',
    originalPriceEgp: 4000,
    currentPriceEgp: 3000,
    channel: 'both',
    externalBuyUrl: 'https://example.com/deal',
    terms: 'Valid while stocks last',
    sizesCsv: '5L',
    colorsCsv: 'Black',
    imageKey: 'img_cat_appliances',
    status: 'pending_review',
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validReport(reporterUid, overrides = {}) {
  const now = new Date();
  return {
    reporterUid,
    offerId: 'off_1',
    offerTitle: 'Air Fryer 5L Deal',
    storeName: 'Cairo Home Hub',
    reasonId: 'wrong_price',
    details: 'Listed price differs at branch.',
    status: 'open',
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync(path.join(__dirname, 'firestore.rules'), 'utf8');
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: '127.0.0.1',
      port: 8085,
    },
  });
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

after(async () => {
  await testEnv.cleanup();
});

describe('SALE Firestore security rules', () => {
  test('denies all unauthenticated reads and writes', async () => {
    const unauthDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
    await assertFails(unauthDb.doc('users/u1').get());
    await assertFails(unauthDb.doc('users/u1').set(validUserProfile('u1')));
    await assertFails(unauthDb.collection('offers').where('status', '==', 'published').get());
    await assertFails(unauthDb.doc('offers/off_1').set(validOffer('u1')));
    await assertFails(unauthDb.doc('reports/rep_1').set(validReport('u1')));
  });

  test('users can manage only their own profile and cannot inject extra fields or future timestamps', async () => {
    const u1Db = testEnv.authenticatedContext('u1').firestore(DATABASE_ID);
    const u2Db = testEnv.authenticatedContext('u2').firestore(DATABASE_ID);

    await assertSucceeds(u1Db.doc('users/u1').set(validUserProfile('u1')));
    await assertSucceeds(u1Db.doc('users/u1').get());
    await assertFails(u2Db.doc('users/u1').get());
    await assertFails(u2Db.doc('users/u1').update({ name: 'Hijack', updatedAt: new Date() }));

    await assertFails(
      u1Db.doc('users/u1').update({
        name: 'Mona Updated',
        extraField: 'nope',
        updatedAt: new Date(),
      })
    );

    const futureDate = new Date(Date.now() + 3600_000);
    await assertFails(
      u1Db.doc('users/u1').update({
        name: 'Future User',
        updatedAt: futureDate,
      })
    );

    await assertSucceeds(
      u1Db.doc('users/u1').update({
        name: 'Mona Updated',
        accountRole: 'buyer',
        updatedAt: new Date(),
      })
    );
  });

  test('users can list and write only their own favorites subcollection', async () => {
    const u1Db = testEnv.authenticatedContext('u1').firestore(DATABASE_ID);
    const u2Db = testEnv.authenticatedContext('u2').firestore(DATABASE_ID);

    const fav = {
      offerId: 'off_1',
      title: 'Air Fryer 5L Deal',
      storeName: 'Cairo Home Hub',
      createdAt: new Date(),
    };
    await assertSucceeds(u1Db.doc('users/u1/favorites/off_1').set(fav));
    await assertSucceeds(u1Db.collection('users/u1/favorites').get());
    await assertFails(u2Db.collection('users/u1/favorites').get());
    await assertFails(u2Db.doc('users/u1/favorites/off_1').delete());
    await assertSucceeds(u1Db.doc('users/u1/favorites/off_1').delete());
  });

  test('owners create pending offers, cannot self-publish, and list queries match filters', async () => {
    const ownerDb = testEnv.authenticatedContext('owner_1').firestore(DATABASE_ID);
    const buyerDb = testEnv.authenticatedContext('buyer_1').firestore(DATABASE_ID);

    // Owner cannot self-publish
    await assertFails(ownerDb.doc('offers/off_pub_bad').set(validOffer('owner_1', { status: 'published' })));

    // Owner creates valid pending offer
    await assertSucceeds(ownerDb.doc('offers/off_1').set(validOffer('owner_1')));
    await assertSucceeds(ownerDb.collection('offers').where('ownerId', '==', 'owner_1').get());

    // Other user cannot read pending offer or list all offers
    await assertFails(buyerDb.doc('offers/off_1').get());
    await assertFails(buyerDb.collection('offers').get());

    // Seed admin and publish the offer
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      const db = ctx.firestore(DATABASE_ID);
      await db.doc('admins/admin_1').set({ role: 'admin' });
    });

    const adminDb = testEnv.authenticatedContext('admin_1').firestore(DATABASE_ID);
    await assertSucceeds(adminDb.doc('offers/off_1').update({ status: 'published', updatedAt: new Date() }));

    // Signed-in buyer can read published offer and query published catalog
    await assertSucceeds(buyerDb.doc('offers/off_1').get());
    await assertSucceeds(buyerDb.collection('offers').where('status', '==', 'published').get());
    await assertFails(buyerDb.doc('offers/off_1').delete());

    // Owner can pause own offer
    await assertSucceeds(ownerDb.doc('offers/off_1').update({ status: 'paused', updatedAt: new Date() }));
  });

  test('reports are scoped to reporter or admin and prevent non-admin status tampering', async () => {
    const u1Db = testEnv.authenticatedContext('u1').firestore(DATABASE_ID);
    const u2Db = testEnv.authenticatedContext('u2').firestore(DATABASE_ID);

    await assertFails(u1Db.doc('reports/rep_bad').set(validReport('u1', { status: 'resolved' })));
    await assertSucceeds(u1Db.doc('reports/rep_1').set(validReport('u1')));
    await assertSucceeds(u1Db.collection('reports').where('reporterUid', '==', 'u1').get());
    await assertFails(u2Db.doc('reports/rep_1').get());
    await assertFails(u1Db.doc('reports/rep_1').update({ status: 'resolved', updatedAt: new Date() }));

    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await ctx.firestore(DATABASE_ID).doc('admins/admin_1').set({ role: 'admin' });
    });
    const adminDb = testEnv.authenticatedContext('admin_1').firestore(DATABASE_ID);
    await assertSucceeds(adminDb.doc('reports/rep_1').update({ status: 'resolved', updatedAt: new Date() }));
  });
});
