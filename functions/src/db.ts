import * as admin from "firebase-admin";
import { getFirestore, Firestore } from "firebase-admin/firestore";
import { HttpsError, CallableRequest } from "firebase-functions/v2/https";

export const FIRESTORE_DATABASE_ID =
  "ai-studio-android-cryptdec-4b4c599d-5dcb-4e3f-a863-84ade9b0605f";

export const ENFORCE_APP_CHECK = process.env.ENFORCE_APP_CHECK === "true";

let initialized = false;
let dbInstance: Firestore | null = null;

export function getDb(): Firestore {
  if (!initialized) {
    if (admin.apps.length === 0) {
      admin.initializeApp();
    }
    initialized = true;
  }
  if (!dbInstance) {
    dbInstance = getFirestore(admin.app(), FIRESTORE_DATABASE_ID);
  }
  return dbInstance;
}

export function requireAuthUid(request: CallableRequest): string {
  const uid = request.auth?.uid;
  if (!uid) {
    throw new HttpsError("unauthenticated", "Authentication required.");
  }
  return uid;
}

export function isValidDocId(id: unknown): id is string {
  return (
    typeof id === "string" &&
    id.length >= 1 &&
    id.length <= 128 &&
    /^[a-zA-Z0-9_-]+$/.test(id)
  );
}

export function friendshipDocId(uidA: string, uidB: string): string {
  return uidA < uidB ? `${uidA}_${uidB}` : `${uidB}_${uidA}`;
}

export function utcDayKey(date: Date = new Date()): string {
  return date.toISOString().slice(0, 10);
}

export function yesterdayUtcDayKey(now: Date = new Date()): string {
  return new Date(now.getTime() - 24 * 60 * 60 * 1000).toISOString().slice(0, 10);
}

export async function assertNotBanned(
  tx: FirebaseFirestore.Transaction,
  db: Firestore,
  collection: "battle_bans" | "trade_bans",
  uid: string
): Promise<void> {
  const banRef = db.collection(collection).doc(uid);
  const snap = await tx.get(banRef);
  if (!snap.exists) return;
  const data = snap.data() || {};
  const expiresAt = data.expiresAt as FirebaseFirestore.Timestamp | null | undefined;
  if (!expiresAt || expiresAt.toMillis() > Date.now()) {
    const label = collection === "battle_bans" ? "battle" : "trade";
    const reason = typeof data.reason === "string" && data.reason.trim() ? `: ${data.reason.trim()}` : "";
    throw new HttpsError(
      "permission-denied",
      `Your account is currently restricted from ${label} actions${reason}.`
    );
  }
}
