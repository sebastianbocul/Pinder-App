/**
 * Looks for people to show on the cards. The app has the same search and rules for projects without functions,
 * in PhonePeopleSearch.kt and MatchingRules.kt, so change both.
 */

const { distanceBetween, geohashQueryBounds } = require("geofire-common");

const DISTANCES = [25, 100, 400, 1000]; // Kilometers of the next searched areas
const BIGGEST_AREA = 1000; // Above it the whole world is searched
const ENOUGH = 10;
const READ_AT_ONCE = 20;

/** @returns the age in full years, or null when the date, like 14/05/1997, is broken */
function ageOn(today, dateOfBirth) {
  const parts = /^(\d{1,2})\/(\d{2})\/(\d{4})$/.exec(dateOfBirth);
  if (!parts) return null;
  const [day, month, year] = parts.slice(1).map(Number);
  const birth = new Date(Date.UTC(year, month - 1, day));
  if (birth.getUTCMonth() !== month - 1 || birth.getUTCDate() !== day) return null;
  const thisMonth = today.getUTCMonth() + 1;
  const hadBirthday = thisMonth > month || (thisMonth === month && today.getUTCDate() >= day);
  return today.getUTCFullYear() - year - (hadBirthday ? 0 : 1);
}

/** Preferences are saved as texts. One that is not a number accepts nobody. */
function accepts(preferences, sex, age, distance) {
  const [youngest, oldest, farthest] = [preferences.minAge, preferences.maxAge, preferences.maxDistance]
    .map((value) => (value === undefined || value === "" ? NaN : Number(value)));
  const isRightSex = preferences.gender === "Any" || (preferences.gender !== undefined && preferences.gender === sex);
  return isRightSex && age !== null && age >= youngest && age <= oldest && distance <= farthest;
}

/** @returns [latitude, longitude], or null when it is missing or broken */
function placeOf(user) {
  const { latitude, longitude } = user.location || {};
  const isCorrect = typeof latitude === "number" && typeof longitude === "number" && Math.abs(latitude) <= 90 && Math.abs(longitude) <= 180;
  return isCorrect ? [latitude, longitude] : null;
}

/** What the app shows. Everything else, like the place or the likes of this person, stays on the server. */
function cardOf(id, person, mutualTags, distance, likesMe) {
  return {
    userId: id,
    name: String(person.name),
    profileImageUrl: person.profileImageUrl || "default",
    images: Object.values(person.images || {}).map((image) => image && image.uri).filter(Boolean),
    gender: person.sex || "",
    dateOfBirth: person.dateOfBirth,
    mutualTags,
    distance: Math.round(distance),
    location: person.location.locality || "",
    likesMe,
    description: person.description || "",
  };
}

/**
 * @param read reads a path of the database
 * @param readArea reads people from `Geofire` whose geohash is between two others
 * @param today gives the current date
 */
function createSearch({ read, readArea, today = () => new Date() }) {
  /** People in the distance, from the nearest one. */
  async function findNear(center, kilometers) {
    const areas = kilometers > BIGGEST_AREA ? [["", "~"]] : geohashQueryBounds(center, kilometers * 1000);
    const found = new Map();
    for (const people of await Promise.all(areas.map(([start, end]) => readArea(start, end)))) {
      for (const [id, person] of Object.entries(people || {})) {
        const place = placeOf({ location: { latitude: person.l && person.l[0], longitude: person.l && person.l[1] } });
        const distance = place && distanceBetween(place, center);
        if (place && distance <= kilometers) found.set(id, { id, distance });
      }
    }
    return [...found.values()].sort(compareDistance);
  }

  function compareDistance(one, other) {
    if (one.id === other.id) return 0;
    return one.distance - other.distance || (one.id < other.id ? -1 : 1);
  }

  /**
   * @param onlyTag the only tag which people have to share, or null when any of them is enough
   * @param after `next` from the previous answer, or null at the start
   * @returns people, and `next` when there can be more of them. Null when my place is not known
   */
  return async function findPeople(myId, onlyTag, after) {
    const me = await read(`Users/${myId}`);
    const center = me && placeOf(me);
    if (!center) return null;
    const myAge = ageOn(today(), me.dateOfBirth);
    const myTags = Object.entries(me.tags || {}).filter(([name]) => onlyTag === null || name.toLowerCase() === onlyTag);
    const { yes = {}, matches = {}, blocked = {} } = me.connections || {};

    async function cardFor(id, likesMe) {
      const person = await read(`Users/${id}`);
      const place = person && placeOf(person);
      if (!place || !person.name) return null;
      const theirs = person.connections || {};
      const isAnswered = [theirs.nope, theirs.blocked, likesMe ? null : theirs.yes].some((people) => people && people[myId]);
      if (isAnswered) return null;
      const distance = distanceBetween(center, place);
      const age = ageOn(today(), person.dateOfBirth);
      const mutualTags = Object.entries(person.tags || {})
        .filter(([name, tag]) => accepts(tag, me.sex, myAge, distance)
          && myTags.some(([myName, myTag]) => myName.toLowerCase() === name && accepts(myTag, person.sex, age, distance)))
        .map(([name]) => name);
      return mutualTags.length > 0 ? cardOf(id, person, mutualTags, distance, likesMe) : null;
    }

    async function cardsFor(ids, likeMe) {
      return (await Promise.all(ids.map((id) => cardFor(id, likeMe)))).filter(Boolean);
    }

    if (myTags.length === 0) return { people: [], next: null };
    // Those who like me are all in the first answer
    const people = after ? [] : await cardsFor(Object.keys(yes).filter((id) => !matches[id] && !blocked[id]), true);
    const enough = people.length + ENOUGH;
    const farthest = Math.max(...myTags.map(([, tag]) => Number(tag.maxDistance) || 0));
    let last = after;
    for (const distance of [...DISTANCES.filter((it) => it < farthest), farthest]) {
      if (last && distance < last.distance) continue;
      const waiting = (await findNear(center, distance))
        .filter((person) => person.id !== myId && !yes[person.id] && !blocked[person.id] && (!last || compareDistance(person, last) > 0));
      while (waiting.length > 0) {
        const next = waiting.splice(0, READ_AT_ONCE);
        people.push(...await cardsFor(next.map((person) => person.id), false));
        last = next.at(-1);
        if (people.length >= enough) return { people, next: last };
      }
    }
    return { people, next: null };
  };
}

module.exports = { createSearch, ageOn };
