import Link from "next/link";
import { House } from "@phosphor-icons/react/dist/ssr";

export default function LifeHeader() {
    return (
      <header>
        <nav>
          <div className="flex  flex-row   items-center justify-center sm:fixed absolute  py-4 px-2 gap-2 w-full">
          
            <Link aria-label="Back" href="/worldChange" className="sm:text-lg text-md text-[#C4B8AC] text-center rounded-lg bg-[#7E674E] px-3 py-1">
            <House size={32} weight="light" />
            </Link>
          </div>
        </nav>
      </header>
    );
  }
  